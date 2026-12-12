# SNOBOL4java — make build | make test | make test T=Tests_FENCE_P | make clean
JAVAC  ?= javac
JAVA   ?= java
CLASSES = build/classes
TESTS   = build/tests
JFLAGS  = -encoding UTF-8 -Xlint:all -Xlint:-serial
TESTDIR = tests/SNOBOL4/Tests

.PHONY: build test clean
build:
	@mkdir -p $(CLASSES)
	$(JAVAC) $(JFLAGS) -d $(CLASSES) src/SNOBOL4/*.java
	cd $(CLASSES) && jar cf ../SNOBOL4.jar SNOBOL4

test: build
	@mkdir -p $(TESTS)
	$(JAVAC) $(JFLAGS) -cp $(CLASSES) -d $(TESTS) $(TESTDIR)/*.java
	cd $(TESTDIR) && $(JAVA) -Xss64m -cp ../../../$(CLASSES):../../../$(TESTS) SNOBOL4.Tests.TestRunner $(T)

clean:
	rm -rf build
