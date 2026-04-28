JAVAC = javac
JAVA_FILES = Driver.java Vertex.java Graph.java StationMap.java

all: Driver.class

Driver.class: $(JAVA_FILES)
	$(JAVAC) $(JAVA_FILES)

javadoc:
	javadoc -d doc *.java

clean:
	rm -f *.class
