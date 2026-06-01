package com.example.infohub.ui.screens.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.infohub.data.db.entity.NoteEntity
import com.example.infohub.ui.components.noteColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    existingNote: NoteEntity? = null,
    onSave: (NoteEntity) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(existingNote?.title ?: "") }
    var content by remember { mutableStateOf(existingNote?.content ?: "") }
    var tags by remember { mutableStateOf(existingNote?.tags ?: "") }
    var category by remember { mutableStateOf(existingNote?.category ?: "default") }
    var colorIndex by remember { mutableStateOf(existingNote?.colorIndex ?: 0) }

    val isEditing = existingNote != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "编辑笔记" else "新建笔记") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    // Color picker
                    noteColors.forEachIndexed { index, color ->
                        IconButton(onClick = { colorIndex = index }) {
                            Surface(
                                shape = androidx.compose.foundation.shape.CircleShape,
                                modifier = Modifier.size(20.dp),
                                color = color,
                                border = if (colorIndex == index) {
                                    androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                } else null
                            ) {}
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    TextButton(
                        onClick = {
                            if (title.isNotBlank() || content.isNotBlank()) {
                                val note = NoteEntity(
                                    id = existingNote?.id ?: 0,
                                    title = title,
                                    content = content,
                                    tags = tags,
                                    category = category,
                                    colorIndex = colorIndex,
                                    isPinned = existingNote?.isPinned ?: false,
                                    createdAt = existingNote?.createdAt ?: System.currentTimeMillis()
                                )
                                onSave(note)
                            }
                        }
                    ) {
                        Text("保存")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("标题") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                singleLine = true
            )

            // Tags
            OutlinedTextField(
                value = tags,
                onValueChange = { tags = it },
                placeholder = { Text("标签（逗号分隔）") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                singleLine = true
            )

            // Rich text toolbar
            RichTextToolbar(
                onBold = { wrapSelection(content, "<b>", "</b>") { content = it } },
                onItalic = { wrapSelection(content, "<i>", "</i>") { content = it } },
                onUnderline = { wrapSelection(content, "<u>", "</u>") { content = it } },
                onBulletList = { content = content + "<ul><li>项目</li></ul>" },
                onHeading = { wrapSelection(content, "<h3>", "</h3>") { content = it } }
            )

            Divider()

            // Content editor
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                placeholder = { Text("开始写笔记...") },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp)
            )
        }
    }
}

@Composable
private fun RichTextToolbar(
    onBold: () -> Unit,
    onItalic: () -> Unit,
    onUnderline: () -> Unit,
    onBulletList: () -> Unit,
    onHeading: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Bold
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface
            ) {
                Text(
                    "B",
                    modifier = Modifier
                        .clickable { onBold() }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            // Italic
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface
            ) {
                Text(
                    "I",
                    modifier = Modifier
                        .clickable { onItalic() }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            // Underline
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface
            ) {
                Text(
                    "U",
                    modifier = Modifier
                        .clickable { onUnderline() }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                )
            }

            // Heading
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface
            ) {
                Text(
                    "H",
                    modifier = Modifier
                        .clickable { onHeading() }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            // Bullet list
            IconButton(onClick = onBulletList, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.FormatListBulleted, contentDescription = "列表")
            }
        }
    }
}

private fun wrapSelection(
    text: String,
    openTag: String,
    closeTag: String,
    onUpdate: (String) -> Unit
) {
    // Simple wrap: append tags at end for now
    // A full implementation would use TextFieldValue with selection
    onUpdate(text + openTag + closeTag)
}
