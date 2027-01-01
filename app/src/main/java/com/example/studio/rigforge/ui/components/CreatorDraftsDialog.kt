package com.example.studio.rigforge.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.studio.rigforge.data.CharacterDraftSummary
import com.example.studio.rigforge.ui.theme.BoneCyan
import com.example.studio.rigforge.ui.theme.PartAmber
import com.example.studio.rigforge.ui.theme.StatusCoral
import com.example.studio.rigforge.ui.theme.StatusEmerald
import com.example.studio.rigforge.ui.theme.StudioObsidian
import com.example.studio.rigforge.ui.theme.StudioOutline
import com.example.studio.rigforge.ui.theme.StudioSurface
import com.example.studio.rigforge.ui.theme.StudioSurfaceElevated
import com.example.studio.rigforge.ui.theme.StudioTextPrimary
import com.example.studio.rigforge.ui.theme.StudioTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CreatorDraftsDialog(
    currentName: String,
    drafts: List<CharacterDraftSummary>,
    canSaveCurrent: Boolean,
    onSaveDraft: (String) -> Unit,
    onLoadDraft: (String) -> Unit,
    onDeleteDraft: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var draftName by remember(currentName) { mutableStateOf(currentName) }
    val dateFormatter = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, StudioOutline),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("creator_drafts_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.FolderOpen,
                        contentDescription = null,
                        tint = BoneCyan,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "Character Drafts",
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioTextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }

                if (canSaveCurrent) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { draftName = it },
                            label = { Text("Draft Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("draft_name_input"),
                        )
                        Button(
                            onClick = { onSaveDraft(draftName.trim().ifEmpty { currentName }) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusEmerald,
                                contentColor = StudioObsidian,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_save_named_draft"),
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save as Draft", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (drafts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(StudioSurfaceElevated)
                            .padding(vertical = 22.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No saved drafts yet.",
                            color = StudioTextSecondary,
                            fontSize = 12.sp,
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                    ) {
                        items(drafts, key = { it.id }) { draft ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = StudioSurfaceElevated,
                                border = BorderStroke(1.dp, StudioOutline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .testTag("draft_item_${draft.id}")
                                    .clickable { onLoadDraft(draft.id) },
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = draft.name,
                                            color = StudioTextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${draft.category.label} • ${dateFormatter.format(Date(draft.updatedAtMs))}",
                                            color = PartAmber,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteDraft(draft.id) },
                                        modifier = Modifier.testTag("delete_draft_${draft.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Delete draft ${draft.name}",
                                            tint = StatusCoral,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = BoneCyan)
                    }
                }
            }
        }
    }
}
