package com.dabi.habitv.framework.plugin.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

public class CommandLineTokenizerTest {

    @Test
    public void emptyAndNull() {
        assertEquals(List.of(), CommandLineTokenizer.tokenize(null));
        assertEquals(List.of(), CommandLineTokenizer.tokenize(""));
        assertEquals(List.of(), CommandLineTokenizer.tokenize("   \t   "));
    }

    @Test
    public void simpleArgs() {
        assertEquals(
                List.of("yt-dlp", "-o", "out.mp4", "https://x/y"),
                CommandLineTokenizer.tokenize("yt-dlp -o out.mp4 https://x/y"));
    }

    @Test
    public void doubleQuotedArg() {
        assertEquals(
                List.of("yt-dlp", "-o", "my video.mp4"), CommandLineTokenizer.tokenize("yt-dlp -o \"my video.mp4\""));
    }

    @Test
    public void singleQuotedArg() {
        assertEquals(List.of("echo", "hello world"), CommandLineTokenizer.tokenize("echo 'hello world'"));
    }

    @Test
    public void escapedQuoteInsideDouble() {
        assertEquals(List.of("echo", "he said \"hi\""), CommandLineTokenizer.tokenize("echo \"he said \\\"hi\\\"\""));
    }

    @Test
    public void multipleWhitespace() {
        assertEquals(List.of("a", "b", "c"), CommandLineTokenizer.tokenize("a  b\tc"));
    }

    @Test
    public void emptyDoubleQuotedArg() {
        assertEquals(List.of("cmd", ""), CommandLineTokenizer.tokenize("cmd \"\""));
    }

    @Test
    public void emptySingleQuotedArg() {
        assertEquals(List.of("cmd", ""), CommandLineTokenizer.tokenize("cmd ''"));
    }
}
