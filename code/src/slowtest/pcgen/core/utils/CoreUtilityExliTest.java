package pcgen.core.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

/**
 * Tests seeded by ExLi's observations of CoreUtility version parsing.
 */
class CoreUtilityExliTest
{
    @Test
    void handlesVersionInputsObservedByExLi()
    {
        assertArrayEquals(new int[] {5, 13, 6},
                CoreUtility.convertVersionToNumber("5.13.6"));

        assertArrayEquals(new int[] {5, 13, 6},
                CoreUtility.convertVersionToNumber("5.13.6 RC1"));

        assertArrayEquals(new int[] {6, 9, 8},
                CoreUtility.convertVersionToNumber("6.09.08.RC1"));
    }

    @Test
    void handlesReleaseCandidateInThirdVersionComponent()
    {
        assertArrayEquals(new int[] {5, 13, 0},
                CoreUtility.convertVersionToNumber("5.13.RC1"));
    }

    @Test
    void continuesParsingAfterNonNumericVersionComponent()
    {
        assertArrayEquals(new int[] {5, 0, 6},
                CoreUtility.convertVersionToNumber("5.beta.6"));
    }
}