#!/bin/sh
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -sourcepath src -d out src/view/MainFrame.java || exit 1
java -Dfile.encoding=UTF-8 -cp "out:lib/*" view.MainFrame
