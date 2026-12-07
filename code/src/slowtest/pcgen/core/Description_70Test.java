package pcgen.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import pcgen.base.lang.StringUtil;
import pcgen.cdom.base.ChooseDriver;
import pcgen.cdom.base.ConcretePrereqObject;
import pcgen.cdom.base.Constants;
import pcgen.cdom.content.CNAbility;
import pcgen.io.EntityEncoder;
import pcgen.persistence.lst.output.prereq.PrerequisiteWriter;
import pcgen.util.Logging;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Paths;
import java.util.Objects;
import static pcgen.core.Description.*;

public class Description_70Test {

    @Test
    void testLine74() throws Exception {
        int currentInd = 0;
        String aString = "%1 test %3 %2";
        int percentInd = 0;
        final String preText = aString.substring(currentInd, percentInd);
        assertEquals("", preText);
    }

    @Test
    void testLine75() throws Exception {
        int currentInd = 0;
        String aString = "%1";
        int percentInd = 0;
        final String preText = aString.substring(currentInd, percentInd);
        assertEquals("", preText);
    }

    @Test
    void testLine76() throws Exception {
        int currentInd = 2;
        String aString = "%1 test %3 %2";
        int percentInd = 8;
        final String preText = aString.substring(currentInd, percentInd);
        assertEquals(" test ", preText);
    }
}
