###Phase 1 obtaining the docker container

##Step 1: Clone exli

##step 2: open the dockerfile in exli and add the code to accept the terms of service

line looks like this: 

RUN cd "$HOME/exli/python" && /bin/bash -c "bash prepare-conda-env.sh"

paste the following lines before it:

RUN conda tos accept --override-channels --channel https://repo.anaconda.com/pkgs/main && \
    conda tos accept --override-channels --channel https://repo.anaconda.com/pkgs/r

##step 3: build the exli docker image: run the following command

Set-Location $workspace\exli

docker build -t exli .

##step 4: build a persistent container: run the following commands:

docker run -it --name exli-pcgen exli /bin/bash

(to stop and start it you can use these commands

docker stop exli-pcgen
docker start -ai exli-pcgen

)

###Phase 2 modifying ExLi to work with pcgen

##Step 6: Activate ExLi and install java 25

to activate:
cd "$HOME/exli/python"

conda activate exli

to install:
sdk list java | grep -E '25\..*-tem'

to activate java 25 (I used java 25.0.5.1+2-tem)

sdk install java 25.0.5.1+2-tem

sdk use java 25.0.5.1+2-tem

java -version

(note, while PCGen uses java 25, ExLi needs java 8 we will be swapping in between)

##Step 7: update ExLi's java parser and jaCoCo dependencies

I created a script to update the dependencies and alter the java parser. 
(that script can be found in the same folder as this readme. labelled update-dependencies.txt)
copy and run it in the docker container

##step 8: rebuild ExLi and rebuild the dependencies:

cd "$HOME/exli/java/raninline"

mvn -DskipTests clean compile

mkdir -p "$HOME/exli/results"

mvn -q dependency:build-classpath \
  -Dmdep.outputFile="$HOME/exli/results/raninline-classpath.txt"


##Step 9: restrict recovery to your target folder: (in this example, I use PCGen Core) 
I wrote a script that you can edit and paste into your docker container's terminal (labelled discovery.txt)


###Phase 3 dsicover target statements

##Step 10: run discovery

this involves the ExLi downloading a clone of our repository at a specific commit hash

Note: if you encounter errors, try to figure out which targeted file caused them and just avoid them in your scope. 
using those failed targets would necessitate further alteration of the java parser (which is really annoying)

run the following in the docker container: (the command contains the commit hash and the target scope, so change at your leisure)

cd "$HOME/exli/python"

mkdir -p "$HOME/exli/results/target-stmt"

TARGETS="$HOME/exli/results/target-stmt/pcgen-core-adf31dae23.txt"

rm -f "$TARGETS"

python -m exli.main find_target_stmts \
  --project_name=boblord14_code-analysis-pcgen \
  --sha=adf31dae23 \
  --target_stmts_path="$TARGETS"

##step 11: check the target manifest:

run the following command to get a list of operations that ExLi supports test generation for. it also shows their file path and line number.
it will create a file to use later

TARGETS="$HOME/exli/results/target-stmt/pcgen-core-adf31dae23.txt"

echo "=== Number of target statements ==="
wc -l "$TARGETS"

echo "=== Files with the most targets ==="
awk -F';' 'NF >= 3 {n[$2]++} END {
    for (f in n) printf "%4d %s\n", n[f], f
}' "$TARGETS" | sort -nr | head -n 30

echo "=== Target types ==="
cut -d';' -f1 "$TARGETS" | sort | uniq -c


###Phase 4 generating the inline Tests

you can repeat the steps in this phase for each file you want to produce tests for (chosen from the manifest)

## step 12: select a source file and its test class

run this inside the docker terminal: (change the file name to your target)

PROJECT="$HOME/exli/_downloads/boblord14_code-analysis-pcgen"
TARGETS="$HOME/exli/results/target-stmt/pcgen-core-adf31dae23.txt"

grep 'CoreUtility.java' "$TARGETS"

run this inside the docker terminal to search for references to your target file in the test suite: (replacing CoreUtility with the class you want)

grep -Rnl 'CoreUtility' \
  "$PROJECT/code/src/test" \
  "$PROJECT/code/src/itest" \
  "$PROJECT/code/src/slowtest" 2>/dev/null


##step 13: compile PCGen and verify the original tests

sdk use java 25.0.5.1+2-tem

cd "$PROJECT"

./gradlew compileJava

then after compilation is done, run the tests to get your starting values: (example again for CoreUtility and its corresponding test class)

./gradlew slowtest \
  --tests pcgen.core.utils.CoreUtilityTest \
  -x itest

##step 14 create the temporary gradle configuration (to be run in the docker container)

I have another script for this called temp-gradle.txt

we use this instead of ExLi's default run command because it was built for Maven

##step 15: run on the selected source file: (example for CoreUtility.java)

setting your target:

SRC="$PROJECT/code/src/java/pcgen/core/utils/CoreUtility.java"

REL="${SRC#"$PROJECT/code/src/java/"}"
ID="${REL//\//_}"
ID="${ID%.java}"

OUT="$HOME/exli/results/pcgen-core/$ID"

mkdir -p "$OUT"

preserving a clean copy beforehand:

if [ ! -f "$SRC.before-exli" ]; then
    cp "$SRC" "$SRC.before-exli"
fi

cp "$SRC.before-exli" "$SRC"

run the ExLi instrumenter:

CP="$HOME/exli/java/raninline/target/classes:$(cat "$HOME/exli/results/raninline-classpath.txt")"

java -cp "$CP" org.raninline.App instrument \
  "$SRC" \
  -1 \
  "$OUT/variables.log" \
  "$OUT/inlinetest-r0.txt" \
  "$OUT/inlinetest-r1.txt" \
  "$PROJECT/build/classes/java/main"



##Step 16: run existing tests on the instrumented source: (coreUtility example)

cd "$PROJECT"

./gradlew \
  -I "$HOME/exli/results/exli-gradle.init.gradle" \
  --no-configuration-cache \
  --rerun-tasks \
  slowtest \
  --tests pcgen.core.utils.CoreUtilityTest \
  -x itest

##step 17: inspect generated tests

R0 represents all collected inline tests
R1 represents the coverage-reduced subset

echo "=== R0: All collected inline tests ==="
wc -l "$OUT/inlinetest-r0.txt"

echo "=== R1: Reduced inline tests ==="
wc -l "$OUT/inlinetest-r1.txt"

echo "=== Examples from R1 ==="
head -n 10 "$OUT/inlinetest-r1.txt"

### Phase 5 convert generated tests to JUnit

##Step 18: restpre original source and insert R1 tests

restore the original:

cp "$SRC.before-exli" "$SRC"

temporarily insert R1 tests:

java -cp "$CP" org.raninline.App add-inline-test \
  "$OUT/inlinetest-r1.txt" \
  -1 \
  "$SRC" \
  false


##Step 19: run the inline-test converter

sdk use java 8.0.302-open

ITEST="$HOME/.m2/repository/org/inlinetest/inlinetest/1.0/inlinetest-1.0.jar"
JUNIT_OUT="$OUT/r1-junit"

mkdir -p "$JUNIT_OUT"

java -cp "$ITEST" org.inlinetest.InlineTestRunnerSourceCode \
  --input_file="$SRC" \
  --assertion_style=junit \
  --output_dir="$JUNIT_OUT" \
  --multiple_test_classes=true \
  --app_src_path="$PROJECT/code/src/java:$PROJECT/code/src/test:$PROJECT/code/src/itest:$PROJECT/code/src/slowtest"

sdk use java 25.0.5.1+2-tem


inspect generated files:

find "$JUNIT_OUT" -type f -print

restpre clean production source code:

cp "$SRC.before-exli" "$SRC"


##Step 20: review generated JUnit tests

for each file:
    1. inspect the values and expected results
    2. determine which methods or other entry points access the target
    3. adapt the test to call that method and assert actual output
    4. remove unnecessary org.inlinetest.ITest imports
    5. Place the reviewed test in the appropriate test set (test, itest, longtest)


###Phase 6 validate your results

##step 21: run the tests through gradle: (replace the name of the class)

./gradlew \
  -I "$HOME/exli/results/exli-gradle.init.gradle" \
  --no-configuration-cache \
  slowtest \
  --tests pcgen.core.utils.CoreUtilityExliTest \
  -x itest

##step 22:

save the results outside of Docker:

<<<<<EXECUTE THIS COMMAND IN A SEPARATE WINDOWS POWERSHELL TERMINAL NOT THE DOCKER CONTAINER>>>>>

$repo = Join-Path $HOME "Documents\Swen777\code-analysis-pcgen"
$out = Join-Path $repo "exli-results\pcgen-core"

New-Item -ItemType Directory -Force -Path $out | Out-Null

docker cp exli-pcgen:/home/itdocker/exli/results/target-stmt/pcgen-core-adf31dae23.txt `
    "$out\target-statements.txt"

docker cp exli-pcgen:/home/itdocker/exli/results/pcgen-core `
    "$out\per-source-results"

Get-ChildItem $out -Recurse -File

