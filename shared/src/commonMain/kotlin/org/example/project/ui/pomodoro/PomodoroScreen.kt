package org.example.project.ui.pomodoro

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import org.jetbrains.compose.resources.decodeToImageBitmap
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.launch

data class TodoItem(val id: Long, val text: String, val done: Boolean = false)

@Composable
fun PomodoroScreen(
    focusMinutes: Int,
    breakMinutes: Int,
    onFocusChange: (Int) -> Unit,
    onBreakChange: (Int) -> Unit,
    secondsLeft: Int,
    isFocus: Boolean,
    isRunning: Boolean,
    plantStage: Int,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit
) {

    var todos by remember { mutableStateOf(loadTodos()) }

// Колбеки:
    val onAdd: (String) -> Unit = { text ->
        if (text.isNotBlank()) {
            todos = todos + TodoItem(id = System.currentTimeMillis(), text = text.trim())
            saveTodos(todos)
        }
    }
    val onToggle: (Long) -> Unit = { id ->
        todos = todos.map { if (it.id == id) it.copy(done = !it.done) else it }
        saveTodos(todos)
    }
    val onDelete: (Long) -> Unit = { id ->
        todos = todos.filterNot { it.id == id }
        saveTodos(todos)
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
        ) {
            val isWide = maxWidth >= 600.dp

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LeftColumn(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        focusMinutes = focusMinutes,
                        breakMinutes = breakMinutes,
                        onFocusChange = onFocusChange,
                        onBreakChange = onBreakChange,
                        secondsLeft = secondsLeft,
                        isFocus = isFocus,
                        isRunning = isRunning,
                        onStart = onStart,
                        onPause = onPause,
                        onReset = onReset
                    )

                    RightColumn(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        todos = todos,
                        plantStage = plantStage,
                        onAdd = onAdd,
                        onToggle = onToggle,
                        onDelete = onDelete
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        PlantCard(
                            stage = plantStage,
                            modifier = Modifier.fillMaxWidth().height(180.dp)
                        )
                    }
                    item {
                        LeftColumn(
                            modifier = Modifier.fillMaxWidth(),
                            focusMinutes = focusMinutes,
                            breakMinutes = breakMinutes,
                            onFocusChange = onFocusChange,
                            onBreakChange = onBreakChange,
                            secondsLeft = secondsLeft,
                            isFocus = isFocus,
                            isRunning = isRunning,
                            onStart = onStart,
                            onPause = onPause,
                            onReset = onReset
                        )
                    }
                    item {
                        TodoCard(
                            modifier = Modifier.fillMaxWidth().height(400.dp),
                            todos = todos,
                            onAdd = onAdd,
                            onToggle = onToggle,
                            onDelete = onDelete
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun LeftColumn(
    modifier: Modifier,
    focusMinutes: Int,
    breakMinutes: Int,
    onFocusChange: (Int) -> Unit,
    onBreakChange: (Int) -> Unit,
    secondsLeft: Int,
    isFocus: Boolean,
    isRunning: Boolean,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DurationInput(
            label = "Концентрація, хв",
            value = focusMinutes,
            onValueChange = onFocusChange
        )
        Spacer(Modifier.height(8.dp))
        DurationInput(
            label = "Відпочинок, хв",
            value = breakMinutes,
            onValueChange = onBreakChange
        )

        Spacer(Modifier.height(24.dp))

        TimerCircle(
            seconds = secondsLeft,
            label = if (isFocus) "Концентрація" else "Відпочинок"
        )

        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onStart, enabled = !isRunning) { Text("▶ Старт") }
            OutlinedButton(onClick = onPause, enabled = isRunning) { Text("⏸ Пауза") }
            OutlinedButton(onClick = onReset) { Text("⟲") }
        }
    }
}


@Composable
private fun RightColumn(
    modifier: Modifier,
    todos: List<TodoItem>,
    plantStage: Int,
    onAdd: (String) -> Unit,
    onToggle: (Long) -> Unit,
    onDelete: (Long) -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PlantCard(
            stage = plantStage,
            modifier = Modifier.fillMaxWidth().height(200.dp)
        )
        TodoCard(
            modifier = Modifier.fillMaxWidth().weight(1f),
            todos = todos,
            onAdd = onAdd,
            onToggle = onToggle,
            onDelete = onDelete
        )
    }
}

@Composable
private fun DurationInput(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    var text by remember(value) { mutableStateOf(value.toString()) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, fontSize = 14.sp)
        OutlinedTextField(
            value = text,
            onValueChange = { new ->
                val filtered = new.filter { it.isDigit() }.take(3)
                text = filtered
                val parsed = filtered.toIntOrNull()
                if (parsed != null && parsed > 0) {
                    onValueChange(parsed)
                }
            },
            modifier = Modifier.width(90.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(fontSize = 16.sp)
        )
    }
}

@Composable
private fun TimerCircle(seconds: Int, label: String) {
    val minutes = seconds / 60
    val secs = seconds % 60
    val text = minutes.toString().padStart(2, '0') + ":" +
            secs.toString().padStart(2, '0')

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(240.dp)
                .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalEncodingApi::class)
@Composable
private fun PlantCard(stage: Int, modifier: Modifier = Modifier) {
    val index = stage.coerceIn(0, 4)

    val base64 = when (index) {
        0 -> PLANT_STAGE_0
        1 -> PLANT_STAGE_1
        else -> PLANT_STAGE_2
    }

    val painter = remember(index) {
        try {
            val bytes = Base64.decode(base64)
            BitmapPainter(bytes.decodeToImageBitmap())
        } catch (e: Exception) {
            null
        }
    }

    Card(modifier = modifier) {
        Box(
            Modifier.fillMaxSize().padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            if (painter != null) {
                Image(
                    painter = painter,
                    contentDescription = "Рослина, стадія $index",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            } else {
                Text("🌱", fontSize = 72.sp)
            }
        }
    }
}

@Composable
private fun TodoCard(
    modifier: Modifier = Modifier,
    todos: List<TodoItem>,
    onAdd: (String) -> Unit,
    onToggle: (Long) -> Unit,
    onDelete: (Long) -> Unit
) {
    var newText by remember { mutableStateOf("") }

    val sorted = remember(todos) {
        todos.sortedBy { it.done }
    }

    Card(modifier = modifier) {
        Column(Modifier.padding(16.dp).fillMaxSize()) {
            Text("ToDo list", fontSize = 20.sp, fontWeight = FontWeight.Bold)

            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newText,
                    onValueChange = { newText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Нове завдання…") },
                    singleLine = true
                )
                IconButton(onClick = {
                    onAdd(newText)
                    newText = ""
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Додати")
                }
            }

            Spacer(Modifier.height(8.dp))

            if (todos.isEmpty()) {
                Text(
                    "Поки що порожньо. Додайте перше завдання.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(sorted, key = { it.id }) { item ->
                        TodoRow(
                            item = item,
                            onToggle = { onToggle(item.id) },
                            onDelete = { onDelete(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TodoRow(
    item: TodoItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Checkbox(checked = item.done, onCheckedChange = { onToggle() })
        Text(
            text = item.text,
            modifier = Modifier.weight(1f),
            fontSize = 16.sp,
            fontWeight = if (item.done) FontWeight.Normal else FontWeight.Medium,
            color = if (item.done)
                MaterialTheme.colorScheme.onSurfaceVariant
            else
                MaterialTheme.colorScheme.onSurface,
            textDecoration = if (item.done) TextDecoration.LineThrough else null
        )
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Видалити")
        }
    }
}