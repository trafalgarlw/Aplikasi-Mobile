package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Category
import com.example.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditNoteScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val editingNote by viewModel.editingNote.collectAsState()
    val categories by viewModel.categories.collectAsState()

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var selectedMood by remember { mutableStateOf("Tenang") }
    var productivityScore by remember { mutableStateOf(3f) } // 1.0 to 5.0

    var categoryExpanded by remember { mutableStateOf(false) }

    // List of available moods with their emojis and descriptions
    val moodList = listOf(
        Pair("Senang", "😊"),
        Pair("Tenang", "😌"),
        Pair("Sedih", "😢"),
        Pair("Cemas", "😰"),
        Pair("Lelah", "😴"),
        Pair("Semangat", "⚡")
    )

    // Prepopulate if editingNote is active
    LaunchedEffect(editingNote, categories) {
        editingNote?.let { note ->
            title = note.title
            content = note.content
            selectedCategory = categories.find { it.id == note.categoryId }
            selectedMood = note.mood
            productivityScore = note.productivityScore.toFloat()
        } ?: run {
            title = ""
            content = ""
            selectedCategory = categories.firstOrNull()
            selectedMood = "Tenang"
            productivityScore = 3f
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (editingNote != null) "Ubah Catatan" else "Tambah Catatan Harian",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.clearEditingNote()
                        onNavigateBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Title Input
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul Catatan") },
                placeholder = { Text("Tulis judul aktivitas atau perasaanmu...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_title_input"),
                shape = RoundedCornerShape(12.dp)
            )

            // Category Selector (Exposed Menu Alternative)
            Column {
                Text(
                    "Kategori Catatan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    val currentCatColor = try {
                        Color(android.graphics.Color.parseColor(selectedCategory?.colorHex ?: "#757575"))
                    } catch (e: Exception) {
                        MaterialTheme.colorScheme.outline
                    }

                    OutlinedButton(
                        onClick = { categoryExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("category_dropdown_trigger"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (selectedCategory != null) {
                                    Icon(
                                        imageVector = getCategoryIcon(selectedCategory!!.icon),
                                        contentDescription = null,
                                        tint = currentCatColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = selectedCategory!!.name,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                } else {
                                    Text(
                                        text = "Pilih Kategori",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Buka Kategori", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        categories.forEach { category ->
                            val colorParsed = try {
                                Color(android.graphics.Color.parseColor(category.colorHex))
                            } catch (e: Exception) {
                                MaterialTheme.colorScheme.secondary
                            }

                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = getCategoryIcon(category.icon),
                                            contentDescription = null,
                                            tint = colorParsed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(category.name, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                },
                                onClick = {
                                    selectedCategory = category
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Mood Rating Select Capsules
            Column {
                Text(
                    "Bagaimana Perasaanmu Hari Ini? (Mood)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Wrap in horizontal grid/flow layout or scrollable flow
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            moodList.take(3).forEach { (moodName, emoji) ->
                                val isSelected = selectedMood == moodName
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedMood = moodName },
                                    label = { Text("$emoji $moodName") },
                                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            moodList.drop(3).forEach { (moodName, emoji) ->
                                val isSelected = selectedMood == moodName
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedMood = moodName },
                                    label = { Text("$emoji $moodName") },
                                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Productivity Rating Slider
            Column {
                val scoreInt = productivityScore.toInt()
                val label = when (scoreInt) {
                    1 -> "Sangat Rendah 😞"
                    2 -> "Rendah 😕"
                    3 -> "Sedang 😐"
                    4 -> "Tinggi 🙂"
                    5 -> "Sangat Tinggi ⚡"
                    else -> "Sedang"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Skala Produktivitas",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Slider(
                        value = productivityScore,
                        onValueChange = { productivityScore = it },
                        valueRange = 1f..5f,
                        steps = 3,
                        modifier = Modifier.weight(1f).testTag("productivity_slider")
                    )
                    
                    // Small indicators
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        repeat(5) { starVal ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (starVal < scoreInt) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Note Content Multi-line input
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Isi Catatan Harian / Jurnal") },
                placeholder = { Text("Tuliskan pengalaman produktivitas, pemikiran, journaling atau hambatan mental yang kamu rasakan hari ini secara mendetail...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp)
                    .testTag("note_content_input"),
                shape = RoundedCornerShape(12.dp),
                maxLines = 15
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Action save button
            Button(
                onClick = {
                    if (title.isNotBlank() && content.isNotBlank() && selectedCategory != null) {
                        viewModel.saveNote(
                            title = title,
                            content = content,
                            categoryId = selectedCategory!!.id,
                            mood = selectedMood,
                            productivityScore = productivityScore.toInt()
                        )
                        viewModel.clearEditingNote()
                        onNavigateBack()
                    }
                },
                enabled = title.isNotBlank() && content.isNotBlank() && selectedCategory != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_note_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = "Simpan")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (editingNote != null) "Simpan Perubahan" else "Simpan Catatan Harian",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
