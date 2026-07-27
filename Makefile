# MeroBank ATM — build and run helpers
#
#   make build     compile the sources into ./out
#   make run       launch the graphical terminal
#   make run-cli   launch the console terminal
#   make clean     remove build output

SRC_DIR := src
OUT_DIR := out
MAIN    := com.meroidea.atm.Main
SOURCES := $(shell find $(SRC_DIR) -name '*.java')

.PHONY: build run run-cli clean

build: $(OUT_DIR)/.built

$(OUT_DIR)/.built: $(SOURCES)
	@mkdir -p $(OUT_DIR)
	javac -d $(OUT_DIR) $(SOURCES)
	@touch $(OUT_DIR)/.built
	@echo "Build complete."

run: build
	java -cp $(OUT_DIR) $(MAIN)

run-cli: build
	java -cp $(OUT_DIR) $(MAIN) --cli

clean:
	rm -rf $(OUT_DIR)
	@echo "Cleaned."
