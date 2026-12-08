package com.maslonka.jiraworklog.ui;

import javax.swing.JTextPane;
import javax.swing.text.SimpleAttributeSet;


final class IssueDocumentBody {
    private IssueDocumentBody() {}
    private static final java.util.regex.Pattern INLINE_BOLD = java.util.regex.Pattern.compile("\\*\\*(.+?)\\*\\*");

    static void appendBody(JTextPane pane, String body, SimpleAttributeSet emphasis) {
        for (var line : body.lines().toList()) {
            int start = pane.getDocument().getLength();
            boolean heading = line.startsWith("# ");
            String content = heading ? line.substring(2) : line;
            var base = heading || (content.endsWith(":") && content.length() < 80) ? emphasis : null;
            var bold = INLINE_BOLD.matcher(content);
            int offset = 0;
            while (bold.find()) {
                IssueDocumentText.append(pane, content.substring(offset, bold.start()), base);
                IssueDocumentText.append(pane, bold.group(1), emphasis);
                offset = bold.end();
            }
            IssueDocumentText.append(pane, content.substring(offset) + "\n", base);
            IssueDocumentParagraph.apply(pane, content, start);
        }
    }

}
