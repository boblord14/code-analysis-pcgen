package pcgen.core.utils;

import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import pcgen.cdom.base.Constants;
import pcgen.core.Equipment;
import pcgen.system.PCGenPropBundle;
import pcgen.util.Logging;
import org.inlinetest.ITest;
import static org.inlinetest.ITest.itest;
import static org.inlinetest.ITest.group;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Paths;
import java.util.Objects;
import org.inlinetest.ITest;
import static pcgen.core.utils.CoreUtility.*;

public class CoreUtility_472Test {

    @Test
    void testLine476() throws Exception {
        String version = "6.99.99";
        String[] tokens = version.split(" |\\.|\\-", 4);
        assertArrayEquals(new String[] { "6", "99", "99" }, tokens);
    }

    @Test
    void testLine477() throws Exception {
        String version = "6.0.0";
        String[] tokens = version.split(" |\\.|\\-", 4);
        assertArrayEquals(new String[] { "6", "0", "0" }, tokens);
    }

    @Test
    void testLine478() throws Exception {
        String version = "5.13.4";
        String[] tokens = version.split(" |\\.|\\-", 4);
        assertArrayEquals(new String[] { "5", "13", "4" }, tokens);
    }

    @Test
    void testLine479() throws Exception {
        String version = "5.13.6";
        String[] tokens = version.split(" |\\.|\\-", 4);
        assertArrayEquals(new String[] { "5", "13", "6" }, tokens);
    }

    @Test
    void testLine480() throws Exception {
        String version = "99.0.0";
        String[] tokens = version.split(" |\\.|\\-", 4);
        assertArrayEquals(new String[] { "99", "0", "0" }, tokens);
    }

    @Test
    void testLine481() throws Exception {
        String version = "2.9.99";
        String[] tokens = version.split(" |\\.|\\-", 4);
        assertArrayEquals(new String[] { "2", "9", "99" }, tokens);
    }

    @Test
    void testLine482() throws Exception {
        String version = "5.13.6 RC1";
        String[] tokens = version.split(" |\\.|\\-", 4);
        assertArrayEquals(new String[] { "5", "13", "6", "RC1" }, tokens);
    }

    @Test
    void testLine483() throws Exception {
        String version = "6.9.0";
        String[] tokens = version.split(" |\\.|\\-", 4);
        assertArrayEquals(new String[] { "6", "9", "0" }, tokens);
    }

    @Test
    void testLine484() throws Exception {
        String version = "0.0.0";
        String[] tokens = version.split(" |\\.|\\-", 4);
        assertArrayEquals(new String[] { "0", "0", "0" }, tokens);
    }

    @Test
    void testLine485() throws Exception {
        String version = "6.99.0";
        String[] tokens = version.split(" |\\.|\\-", 4);
        assertArrayEquals(new String[] { "6", "99", "0" }, tokens);
    }

    @Test
    void testLine486() throws Exception {
        String version = "6.9.99";
        String[] tokens = version.split(" |\\.|\\-", 4);
        assertArrayEquals(new String[] { "6", "9", "99" }, tokens);
    }

    @Test
    void testLine487() throws Exception {
        String version = "6.09.08.RC1";
        String[] tokens = version.split(" |\\.|\\-", 4);
        assertArrayEquals(new String[] { "6", "09", "08", "RC1" }, tokens);
    }
}
