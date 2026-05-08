JAVAC = javac
JAVA_FILES = src/*.java src/backend/*.java src/frontend/*.java

all: RailRoute.class

RailRoute.class: $(JAVA_FILES)
	$(JAVAC) $(JAVA_FILES) -d build

javadoc:
	javadoc -d doc $(JAVA_FILES)

clean:
	rm -f build/*.class
