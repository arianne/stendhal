/* $Id$ */
/***************************************************************************
 *                      (C) Copyright 2003 - Marauroa                      *
 ***************************************************************************
 ***************************************************************************
 *                                                                         *
 *   This program is free software; you can redistribute it and/or modify  *
 *   it under the terms of the GNU General Public License as published by  *
 *   the Free Software Foundation; either version 2 of the License, or     *
 *   (at your option) any later version.                                   *
 *                                                                         *
 ***************************************************************************/
package games.stendhal.server.actions;

import static games.stendhal.common.constants.Actions.OUTFIT;
import static games.stendhal.common.constants.Actions.VALUE;

import java.util.regex.Pattern;

import games.stendhal.common.constants.SkinColor;
import games.stendhal.server.core.engine.GameEvent;
import games.stendhal.server.entity.Outfit;
import games.stendhal.server.entity.player.Player;
import marauroa.common.game.RPAction;

/**
 * Changes the outfit for the player
 */
public class OutfitAction implements ActionListener {
	private static final String COLOR_MAP = "outfit_colors";

	/**
	 * Valid color values are decimal 24-bit RGB values, or signed 32-bit ARGB
	 * values with an opaque alpha channel as sent by the Java client.
	 */
	private static final Pattern COLOR_PATTERN = Pattern.compile("-?[0-9]{1,8}");
	private static final int MIN_COLOR = -0x1000000; // 0xFF000000 as signed int
	private static final int MAX_COLOR = 0xFFFFFF;

	public static void register() {
		CommandCenter.register(OUTFIT, new OutfitAction());
		// backward compatibility
		CommandCenter.register("outfit", new OutfitAction());
	}

	/**
	 * Changes Player's outfit to the value provided in action.
	 * @param player whose outfit is to be changed. Must not be <code>null</code>.
	 * @param action the action containing the outfit info in the attribute 'value'. Must not be <code>null</code>.
	 */
	@Override
	public void onAction(final Player player, final RPAction action) {
		if (action.has(VALUE)) {
			final Outfit outfit = new Outfit(action.get(VALUE));

			if (outfit.isChoosableByPlayers()) {
				new GameEvent(player.getName(), OUTFIT,
						action.get(VALUE)).raise();
				// hack
				player.setOutfitWithDetail(outfit, false);
				//player.setOutfit(outfit, false);

				// Players may change hair color
				setOrRemoveColor(player, "hair", action.get("hair"));

				// Players may change eyes color
				setOrRemoveColor(player, "eyes", action.get("eyes"));

				// Players may change dress color
				setOrRemoveColor(player, "dress", action.get("dress"));

				// Players may change skin color
				final String skin = action.get("skin");
				final Integer skinColor = parseColor(skin);
				// Only allow certain skin colors.
				if (skinColor != null && SkinColor.isValidColor(skinColor)) {
					player.put(COLOR_MAP, "skin", skin);
				} else {
					player.remove(COLOR_MAP, "skin");
				}
			}
		}
	}

	/**
	 * Store a player-selectable outfit color after validating it.
	 *
	 * @param player player whose outfit color is changed
	 * @param key outfit color layer name
	 * @param color client supplied color value
	 */
	private static void setOrRemoveColor(final Player player, final String key, final String color) {
		if (parseColor(color) != null) {
			player.put(COLOR_MAP, key, color);
		} else {
			player.remove(COLOR_MAP, key);
		}
	}

	/**
	 * Parse and validate a client supplied outfit color.
	 *
	 * @param color color value as sent by the client
	 * @return the parsed color, or <code>null</code> if the value is invalid
	 */
	private static Integer parseColor(final String color) {
		if (color == null || !COLOR_PATTERN.matcher(color).matches()) {
			return null;
		}
		try {
			final int value = Integer.parseInt(color);
			if (value < MIN_COLOR || value > MAX_COLOR) {
				return null;
			}
			return value;
		} catch (final NumberFormatException e) {
			return null;
		}
	}
}
