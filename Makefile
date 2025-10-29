sudoku_str:=
sudoku_num:=

ifneq ($(sudoku_str),)
override sudoku_str:=--sudoku-str=$(sudoku_str)

endif

ifneq ($(sudoku_num),)
override sudoku_num:=--sudoku-num=$(sudoku_num)

endif

dir_src:=src
dir_build:=build

name_output:=SudokuSolver.jar
name_main_class:=sudoku.Main

ifeq ($(OS),Windows_NT)
JAVA:='C:\Program Files\Java\jdk-21\bin\java.exe'
JAVAC:='C:\Program Files\Java\jdk-21\bin\javac.exe'
JAR:='C:\Program Files\Java\jdk-21\bin\jar.exe'
SOURCES:=$(wildcard $(dir_src)/**/*.java)

else
JAVA:=java
JAVAC:=javac
JAR:=jar
SOURCES:=$(shell find $(dir_src) -name "*.java")

endif

CLASSES:=$(patsubst $(dir_src)/%.java,$(dir_build)/%.class,$(SOURCES))
# This adds '$(dir_build)/' to the front, replaces '.' with '/', and adds '.class' to the end.
# Getting us class-file of the main-class file
MAINCLASS_CLASSFILE = $(dir_build)/$(subst .,/,$(name_main_class)).class


.PHONY: all rebuild run test clean

.DELETE_ON_ERROR:
all: $(dir_build)

$(dir_build)/%.class: $(dir_src)/%.java
	mkdir -p $(dir_build)
	$(JAVAC) -d $(dir_build) -sourcepath $(dir_src) -classpath $(dir_build) $<

$(dir_build): $(MAINCLASS_CLASSFILE) $(CLASSES)
	@echo "echo ... > $(dir_build)/Manifest.txt"
	@echo "Manifest-Version: 1.0" > $(dir_build)/Manifest.txt
	@echo "Main-Class: $(name_main_class)" >> $(dir_build)/Manifest.txt
	@echo "" >> $(dir_build)/Manifest.txt
	$(JAR) -cfm $(dir_build)/$(name_output) $(dir_build)/Manifest.txt -C $(dir_build) .

rebuild:
	$(MAKE) clean
	$(MAKE)

run: $(dir_build)
	@$(JAVA) -jar $(dir_build)/$(name_output) $(sudoku_str)$(sudoku_num)

test: $(dir_build)
	@echo "Nothing set up for test."
	@# $(JAVA) -jar $(dir_build)/$(name_output)

clean:
	rm -r $(dir_build)
