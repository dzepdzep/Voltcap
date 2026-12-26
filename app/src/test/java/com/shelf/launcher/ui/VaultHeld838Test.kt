package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Test

/** Update 838 (D695): Save Vault's list changing by itself keeps the save you're on. */
class VaultHeld838Test {
    private val keys = listOf("a", "b", "c", "d")

    @Test fun theSaveYoureOnStays() {
        val on = VaultHeld("c", 2, "recent")
        assertEquals(3, vaultSelection(on, listOf("new", "a", "b", "c", "d"), "recent"))
        assertEquals("hidden: the one in its place", 2, vaultSelection(on, listOf("a", "b", "d"), "recent"))
        assertEquals("the last one hidden", 2, vaultSelection(VaultHeld("d", 3, "recent"), listOf("a", "b", "c"), "recent"))
    }

    @Test fun elseItIsTheFirst() {
        assertEquals("just opened", 0, vaultSelection(VaultHeld(), keys, "recent"))
        assertEquals("another order", 0, vaultSelection(VaultHeld("c", 2, "recent"), keys, "name"))
        assertEquals("nothing picked yet: newest first", 0, vaultSelection(VaultHeld("a", 0, "recent"), listOf("new", "a"), "recent"))
        assertEquals(0, vaultSelection(VaultHeld("c", 2, "recent"), emptyList(), "recent"))
    }
}
