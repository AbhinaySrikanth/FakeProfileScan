package com.fakeprofilescan.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.fakeprofilescan.app.ui.theme.Space

@Composable
fun LearnScreen() {
    ScreenColumn(title = "Safety", spacing = Space.m) {
        Panel {
            SectionHeading("Limits of this tool", AppIcons.Info)
            Body(
                "Scores come from a small public dataset and a simple statistical model. Real accounts can score high and " +
                    "fake ones can score low. Use the result as one input, never as a verdict."
            )
        }
        Article(
            AppIcons.Alert, "Common signs of scam or spam profiles",
            "Very new or empty profiles with many followed accounts, usernames that are mostly digits, copied or stock " +
                "photos, urgent requests for money or codes, and links to unrelated sites.",
        )
        Article(
            AppIcons.Question, "Before you follow, message or pay",
            "Look at posting history and comments, search the name elsewhere, and confirm through a channel you already " +
                "trust. Never share one-time codes, passwords or card details.",
        )
        Article(
            AppIcons.Person, "If someone is impersonating you",
            "Collect screenshots and the profile link, then use the platform's own impersonation report form. " +
                "Tell friends so they do not engage.",
        )
        Article(
            AppIcons.Flag, "Reporting",
            "Fake Profile Scan does not report accounts. Use the report option inside the platform, which is the only " +
                "route that can lead to action.",
        )
    }
}

// Section already draws the hairline and the heading.
@Composable
private fun Article(icon: ImageVector, title: String, body: String) = Section(title, icon) { Body(body) }

@Composable
private fun Body(text: String) = Text(text, style = MaterialTheme.typography.bodyLarge)
