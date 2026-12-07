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
        String version = "5.13.6";
        String[] tokens = version.split(" |\\.|\\-", 4);
        assertArrayEquals(new String[] { "5", "13", "6" }, tokens);
    }
}
