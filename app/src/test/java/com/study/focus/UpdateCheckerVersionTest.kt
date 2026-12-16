package com.study.focus

import org.junit.Assert.assertEquals
import org.junit.Test

class UpdateCheckerVersionTest {
    @Test
    fun alphabeticBuildRevisionsIncreaseAfterBaseVersion() {
        assertEquals(1, UpdateChecker.compareVersions("1.0.5a", "1.0.5").compareTo(0))
        assertEquals(1, UpdateChecker.compareVersions("1.0.5b", "1.0.5a").compareTo(0))
        assertEquals(-1, UpdateChecker.compareVersions("1.0.5", "1.0.5a").compareTo(0))
    }

    @Test
    fun nextPatchVersionIsNewerThanAnySuffixOfPreviousPatch() {
        assertEquals(1, UpdateChecker.compareVersions("1.0.6", "1.0.5z").compareTo(0))
    }

    @Test
    fun minorAndMajorComponentsAreComparedNumerically() {
        assertEquals(1, UpdateChecker.compareVersions("1.1.0", "1.0.99z").compareTo(0))
        assertEquals(1, UpdateChecker.compareVersions("2.0.0", "1.99.99z").compareTo(0))
    }

    @Test
    fun suffixComparisonIsCaseInsensitive() {
        assertEquals(0, UpdateChecker.compareVersions("1.0.5A", "1.0.5a"))
    }
}
