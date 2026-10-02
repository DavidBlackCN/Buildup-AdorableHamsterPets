"""Check navigation with the CommonMark parser bundled in the installed Modonomicon JAR.

Usage: python tools/verify_guidebook_markdown.py path/to/modonomicon.jar
Requires a JDK (JAVA_HOME or java on PATH); no additional Python packages.
"""
import base64
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import zipfile

SOURCE = r'''
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;
import org.commonmark.parser.Parser;
import org.commonmark.node.*;

class GuidebookMarkdownCheck {
    public static void main(String[] args) throws Exception {
        var parser = Parser.builder().build();
        var pattern = Pattern.compile("\\]\\(((?:entry|category)://[^)]*)\\)");
        int texts = 0;
        int links = 0;
        int failures = 0;
        var input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        for (String line; (line = input.readLine()) != null;) {
            var fields = line.split("\t", 2);
            var markdown = new String(Base64.getDecoder().decode(fields[1]), StandardCharsets.UTF_8);
            var expected = new ArrayList<String>();
            var actual = new ArrayList<String>();
            pattern.matcher(markdown).results().forEach(m -> expected.add(m.group(1)));
            parser.parse(markdown).accept(new AbstractVisitor() {
                @Override public void visit(Link link) {
                    if (link.getDestination().startsWith("entry://") || link.getDestination().startsWith("category://")) {
                        actual.add(link.getDestination());
                    }
                    visitChildren(link);
                }
            });
            if (!expected.equals(actual)) {
                System.err.println(fields[0] + ": navigation parsed as literal text");
                failures++;
            }
            texts++;
            links += actual.size();
        }
        if (failures > 0) throw new AssertionError(failures + " invalid navigation translations");
        System.out.println("CommonMark navigation PASS: " + texts + " translations, " + links + " links");
    }
}
'''

root = Path(__file__).resolve().parents[1]
rows = []
for path in (root / "src/main/resources/assets/adorablehamsterpets/lang").glob("*.json"):
    for key, value in json.loads(path.read_text(encoding="utf-8")).items():
        if key.startswith("book."):
            rows.append(path.stem + ":" + key + "\t" + base64.b64encode(value.encode("utf-8")).decode("ascii"))

java = str(Path(os.environ["JAVA_HOME"]) / "bin/java") if "JAVA_HOME" in os.environ else "java"
with tempfile.TemporaryDirectory(prefix="ahp-markdown-") as directory:
    temp = Path(directory)
    with zipfile.ZipFile(sys.argv[1]) as mod:
        jars = [name for name in mod.namelist() if Path(name).name.startswith("commonmark-0.") and name.endswith(".jar")]
        assert len(jars) == 1, "Expected one bundled CommonMark core library"
        (temp / "commonmark.jar").write_bytes(mod.read(jars[0]))
    (temp / "GuidebookMarkdownCheck.java").write_text(SOURCE, encoding="utf-8")
    subprocess.run([java, "--class-path", str(temp / "commonmark.jar"), str(temp / "GuidebookMarkdownCheck.java")],
                   input="\n".join(rows) + "\n", text=True, encoding="utf-8", check=True)
