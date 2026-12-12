// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.lock

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockTest {
    @Test
    fun `pin hashing verifies only the right pin`() {
        val salt = PinHasher.newSalt()
        val hash = PinHasher.hash("1234", salt)
        assertTrue(PinHasher.verify("1234", salt, hash))
        assertFalse(PinHasher.verify("9999", salt, hash))
        assertFalse(PinHasher.verify("1234", "", ""))
        assertTrue(hash != "1234")
    }

    @Test
    fun `lock timing honours delay and session`() {
        assertFalse(LockTiming.shouldLock(false, 0, 1000, 0, false))
        assertTrue(LockTiming.shouldLock(true, 0, 1000, 0, false))
        assertFalse(LockTiming.shouldLock(true, 1000, 2000, 5, true))
        assertTrue(LockTiming.shouldLock(true, 1000, 1000 + 5 * 60_000, 5, true))
        assertTrue(LockTiming.shouldLock(true, 1000, 1000, 0, true))
    }
}
