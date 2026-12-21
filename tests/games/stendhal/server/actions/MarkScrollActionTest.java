/***************************************************************************
 *                   (C) Copyright 2026 - Faiumoni e. V.                   *
 ***************************************************************************
 ***************************************************************************
 *                                                                         *
 *   This program is free software; you can redistribute it and/or modify  *
 *   it under the terms of the GNU General Public License as published by  *
 *   the Free Software Foundation; either version 2 of the License, or     *
 *   (at your option) any later version.                                   *
 *
 ***************************************************************************/
package games.stendhal.server.actions;

import static org.junit.Assert.assertEquals;

import org.junit.BeforeClass;
import org.junit.Test;

import games.stendhal.server.core.engine.SingletonRepository;
import games.stendhal.server.core.engine.StendhalRPZone;
import games.stendhal.server.entity.item.StackableItem;
import games.stendhal.server.entity.player.Player;
import games.stendhal.server.maps.MockStendlRPWorld;
import marauroa.common.Log4J;
import marauroa.common.game.RPAction;
import utilities.PlayerTestHelper;

public class MarkScrollActionTest {

	@BeforeClass
	public static void setUpBeforeClass() {
		MockStendlRPWorld.get();
		Log4J.init();
	}

	@Test
	public void testRejectsNonPositiveQuantities() {
		final Player player = PlayerTestHelper.createPlayer("bob");
		final StackableItem emptyScroll = (StackableItem)
				SingletonRepository.getEntityManager().getItem("empty scroll");
		emptyScroll.setQuantity(2);
		player.equipToInventoryOnly(emptyScroll);
		final StendhalRPZone zone = new StendhalRPZone("zone");
		zone.add(player);

		for (int quantity : new int[] {0, -1}) {
			final RPAction action = new RPAction();
			action.put("quantity", quantity);
			new MarkScrollAction().onAction(player, action);
		}

		assertEquals(2, player.getNumberOfEquipped("empty scroll"));
		assertEquals(0, player.getNumberOfEquipped("marked scroll"));
		assertEquals(0, zone.getItemsOnGround().size());
	}
}
