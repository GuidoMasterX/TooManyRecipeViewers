package dev.nolij.toomanyrecipeviewers.impl.jei.common.network;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConnectionToServerTest {
	
	@Test
	void slotIndexBoundsAcceptEveryOpenMenuSlotAndNothingElse() {
		assertTrue(ConnectionToServer.isSlotIndexValid(0, 5));
		assertTrue(ConnectionToServer.isSlotIndexValid(4, 5));
		assertFalse(ConnectionToServer.isSlotIndexValid(5, 5));
		assertFalse(ConnectionToServer.isSlotIndexValid(-1, 5));
		assertFalse(ConnectionToServer.isSlotIndexValid(0, 0));
	}
}
