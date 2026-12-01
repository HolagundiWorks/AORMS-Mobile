package com.holagundi.aorms.mobile.ui

import com.holagundi.aorms.mobile.ui.theme.CarbonButton as Button
import com.holagundi.aorms.mobile.ui.theme.CarbonOutlinedButton as OutlinedButton
import com.holagundi.aorms.mobile.ui.theme.CarbonTextButton as TextButton

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.holagundi.aorms.mobile.R
import com.holagundi.aorms.mobile.data.RecordKind
import com.holagundi.aorms.mobile.domain.CoordinationWorkflow
import com.holagundi.aorms.mobile.ui.theme.AormsField
import com.holagundi.aorms.mobile.ui.theme.CarbonDropdown
import com.holagundi.aorms.mobile.ui.theme.CarbonDropdownOption
import com.holagundi.aorms.mobile.ui.theme.CarbonNoticeKind
import com.holagundi.aorms.mobile.ui.theme.CarbonTile
import com.holagundi.aorms.mobile.ui.theme.ScreenTitle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoordinationPane(suite: SuiteProjectViewModel) {
    val items by suite.coordination.collectAsStateWithLifecycle()
    val operationNotice by suite.operationNotice.collectAsStateWithLifecycle()
    var selectedId by rememberSaveable { mutableStateOf(-1L) }
    var type by rememberSaveable { mutableStateOf(CoordinationWorkflow.RFI) }
    var subject by rememberSaveable { mutableStateOf("") }
    var discipline by rememberSaveable { mutableStateOf("Architectural") }
    var location by rememberSaveable { mutableStateOf("") }
    var question by rememberSaveable { mutableStateOf("") }
    var raisedBy by rememberSaveable { mutableStateOf("") }
    var assignedTo by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(operationNotice) {
        val notice = operationNotice ?: return@LaunchedEffect
        if (
            selectedId > 0L &&
            notice.kind == CarbonNoticeKind.SUCCESS &&
            notice.message == "Coordination status updated."
        ) {
            note = ""
            selectedId = -1L
        }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(com.holagundi.aorms.mobile.ui.theme.CarbonSpacing.stack),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item { ScreenTitle(stringResource(R.string.coordination_heading)) }
        item {
            Text(stringResource(R.string.coordination_body), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (items.isEmpty()) {
            item {
                Text(stringResource(R.string.coordination_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(items, key = { it.id }) { item ->
            val open = selectedId == item.id
            CarbonTile(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { selectedId = if (open) -1L else item.id }) {
                        Column(Modifier.fillMaxWidth()) {
                            Text(item.referenceNumber, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                            Text(item.subject, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                        }
                    }
                    Text("${item.type} · ${item.status}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    RecordActions(RecordKind.COORDINATION, item.id, item.subject)
                    if (open) {
                        Text(item.questionOrRequirement)
                        if (item.response.isNotBlank()) Text("Response: ${item.response}")
                        Text("${item.discipline} · ${item.location}", style = MaterialTheme.typography.bodySmall)
                        val next = CoordinationWorkflow.allowedNextStatuses(item.type, item.status)
                        if (next.isNotEmpty()) {
                            AormsField(note, { note = it }, stringResource(R.string.coordination_response), singleLine = false)
                            next.forEach { status ->
                                OutlinedButton(
                                    onClick = { suite.transitionCoordination(item.id, status, note) },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                ) { Text(status) }
                            }
                        }
                    }
                }
            }
        }
        item {
            CarbonTile(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.coordination_new), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                    CarbonDropdown(
                        label = "Type",
                        options = listOf(
                            CoordinationWorkflow.RFI,
                            CoordinationWorkflow.SUBMITTAL,
                            CoordinationWorkflow.SITE_INSTRUCTION,
                        ).map { CarbonDropdownOption(it, it) },
                        selectedId = type,
                        onSelected = { type = it },
                    )
                    AormsField(subject, { subject = it }, stringResource(R.string.coordination_subject))
                    AormsField(question, { question = it }, stringResource(R.string.coordination_question), singleLine = false)
                    AormsField(discipline, { discipline = it }, stringResource(R.string.coordination_discipline))
                    AormsField(location, { location = it }, stringResource(R.string.snag_location))
                    AormsField(raisedBy, { raisedBy = it }, "Raised by")
                    AormsField(assignedTo, { assignedTo = it }, stringResource(R.string.snag_assigned))
                    Button(
                        onClick = {
                            val submitted = listOf(subject, question); suite.addCoordination(type, subject, discipline, location, question, raisedBy, assignedTo).onSuccess { if (listOf(subject, question) == submitted) { subject = ""; question = "" } }
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { Text(stringResource(R.string.coordination_save)) }
                }
            }
        }
    }
}
