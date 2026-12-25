package com.shelf.launcher.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.BiosFound
import com.shelf.launcher.data.BiosGrade
import com.shelf.launcher.data.BiosManager
import com.shelf.launcher.data.BiosReport
import com.shelf.launcher.data.BiosSetup
import com.shelf.launcher.data.BiosStatus
import com.shelf.launcher.data.ConsoleNames
import com.shelf.launcher.ui.theme.Ds
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The BIOS Manager's words (pure, tested). */
internal object BiosWords {
    fun files(n: Int) = if (n == 1) "1 file" else "$n files"

    fun summary(r: BiosReport): String {
        val good = r.found.filter { it.usable }.distinctBy { it.sum.md5 }.size
        val need = r.statuses.filter { it.target.required }.map { it.target.platform }.distinct().size
        val miss = r.missing.map { it.target.platform }.distinct().size
        return when {
            r.statuses.isEmpty() -> "None of your emulators needs a BIOS for the consoles you have. Good BIOS files found: $good."
            miss == 0 && need == 0 -> "Nothing here must have a BIOS. Good BIOS files found: $good."
            miss == 0 -> "Every console that must have a BIOS has one. Good BIOS files found: $good."
            else -> "Consoles without a BIOS they must have: $miss. Good BIOS files found: $good."
        }
    }

    /** One line for an emulator: what it has. */
    fun state(s: BiosStatus): String = when {
        s.target.any != null -> if (s.have > 0) "Ready, ${files(s.have)}" else if (s.target.required) "Missing: any ${ConsoleNames.label(s.target.platform)} BIOS" else "Optional, none found"
        s.ready && s.target.required -> "Ready, ${files(s.have)}"
        !s.ready && s.target.needOne -> "Missing: one of " + s.lines.filter { !it.slot.optional }.joinToString(", ") { it.slot.base }
        !s.ready -> "Missing: " + s.lines.filter { !it.slot.optional && it.found == null }.joinToString(", ") { it.slot.base }
        s.have > 0 -> "Optional, ${files(s.have)} found"
        else -> "Optional, none found"
    }

    /** Where the emulator gets it from. */
    fun way(s: BiosStatus): String? = when {
        s.have == 0 -> null
        s.target.places.isNotEmpty() -> "Set up puts it where ${s.target.emulator} looks: " + s.target.places.joinToString(", ") { short(it.path) }
        else -> "Android keeps this emulator's own folder private. In ${s.target.emulator}, ${s.target.pick}. The folder: ${short(BiosManager.folder().path)}/${s.target.folder}"
    }

    fun short(path: String) = path.removePrefix("/storage/emulated/0/")

    /** Why a file has no Delete; null: it has one. */
    fun stays(f: BiosFound): String? = when {
        f.source.entry != null -> "Inside a zip, so it stays"
        f.fixed -> "In an emulator's or your games' folder, so it stays"
        else -> null
    }

    fun deleted(d: com.shelf.launcher.data.BiosEngine.Deleted): String = buildList {
        add("Deleted: ${files(d.gone)}.")
        if (d.last.isNotEmpty()) add("Kept, the last copy of a file your emulators need: " + d.last.joinToString(", ") { short(it) } + ".")
        if (d.changed.isNotEmpty()) add("Kept, changed since the check or can't be deleted: " + d.changed.joinToString(", ") { short(it) } + ".")
    }.joinToString(" ")

    fun done(b: BiosSetup): String = buildList {
        add(if (b.made + b.placed == 0 && b.failed.isEmpty()) "Everything was in place already." else "Set up: ${files(b.made)} into Voltcap/BIOS, ${files(b.placed)} into emulators' folders.")
        if (b.removed > 0) add("${files(b.removed)} no emulator here needs any more left Voltcap/BIOS; your originals are untouched.")
        if (b.kept.isNotEmpty()) add("Left alone, a different file is there: " + b.kept.joinToString(", ") { short(it) } + ".")
        if (b.failed.isNotEmpty()) add("Couldn't be written: " + b.failed.joinToString(", ") { short(it) } + ".")
    }.joinToString(" ")
}

/**
 * Update 820: Settings > Emulators > BIOS Manager. Finds your BIOS files by their content, says what each console's emulator
 * has and misses, builds the organised folder, and takes the collection to another handheld as one zip.
 */
@Composable
internal fun BiosManagerCard(platforms: List<String>, romRoot: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var round by remember { mutableStateOf(0) }
    var folders by remember { mutableStateOf(BiosManager.userFolders(context)) }
    var picking by remember { mutableStateOf(false) }
    var report by remember { mutableStateOf<BiosReport?>(null) }
    var looked by remember { mutableStateOf(0) }
    var problem by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var allowed by remember { mutableStateOf(BiosManager.canWrite()) }
    // (Back from Android's own page: the keys follow what was allowed there.)
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(owner) {
        val o = androidx.lifecycle.LifecycleEventObserver { _, e ->
            if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME && BiosManager.canWrite() != allowed) { allowed = !allowed; round++ }
        }
        owner.lifecycle.addObserver(o)
        onDispose { owner.lifecycle.removeObserver(o) }
    }

    LaunchedEffect(platforms, romRoot, round, folders) {
        problem = null; looked = 0
        runCatching { withContext(Dispatchers.IO) { BiosManager.check(context, platforms, romRoot) { looked = it } } }
            .onSuccess { report = it }
            .onFailure { if (it is kotlinx.coroutines.CancellationException) throw it else problem = "The check stopped: ${it.message ?: it.javaClass.simpleName}" }
    }

    /** One job at a time, off the main thread; what came of it is said under the keys, then the files are looked at again. */
    fun job(name: String, work: (BiosReport) -> String) {
        val r = report ?: return
        if (busy != null) return
        busy = name; message = null
        scope.launch {
            message = runCatching { withContext(Dispatchers.IO) { work(r) } }.getOrElse { if (it is kotlinx.coroutines.CancellationException) throw it else "That didn't work: ${it.message ?: it.javaClass.simpleName}" }
            busy = null; round++
        }
    }

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) job("Exporting") { r -> "Exported ${BiosWords.files(BiosManager.export(context, r, uri))}. On the other handheld: BIOS Manager > Import." }
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) job("Importing") { r ->
            val i = BiosManager.import(context, r, uri)
            if (i.added + i.had + i.other == 0) "Nothing in it: that file is empty or not a zip." else "Imported ${BiosWords.files(i.added)}." + (if (i.had > 0) " You had ${i.had} already." else "") + (if (i.other > 0) " Left out, not a known BIOS: ${i.other}." else "") +
                (if (i.added > 0) " Now choose Set up BIOS files." else "")
        }
    }

    SettingsHeading("BIOS Manager")
    ShelfCard {
        val r = report
        SectionLabel("BIOS files for your consoles")
        MutedNote(problem ?: when {
            busy != null -> "$busy, please wait."
            r == null -> if (looked > 0) "Checking your files by content: $looked looked at." else "Checking your files by content."
            else -> BiosWords.summary(r)
        })
        message?.let { Spacer(Modifier.height(6.dp)); Text(it, color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, lineHeight = 16.sp) }
        Spacer(Modifier.height(10.dp))
        ChipFlow {
            if (allowed) {
                Chip("Set up BIOS files", enabled = busy == null && r != null) { job("Setting up") { BiosWords.done(BiosManager.setUp(it)) } }
                Chip("Check again", accent = false, enabled = busy == null) { message = null; round++ }
                Chip("Add a BIOS folder", accent = false) { picking = true }
                Chip("Import a zip", accent = false, enabled = busy == null && r != null) { runCatching { import.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) }.onFailure { message = "This handheld has no file picker." } }
                Chip("Export as a zip", accent = false, enabled = busy == null && r != null && r.found.any { it.usable }) { runCatching { export.launch("voltcap-bios.zip") }.onFailure { message = "This handheld has no file picker." } }
            } else Chip("Allow all files access") {
                runCatching {
                    context.startActivity(android.content.Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                        .setData(android.net.Uri.parse("package:" + context.packageName)).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        MutedNote("Your files are only read; one is deleted only if you choose Delete on it. Set up copies what your emulators need into Voltcap/BIOS, one folder per emulator. Voltcap has no BIOS files and downloads none: use those from your own consoles.")
        if (folders.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                folders.sorted().forEach { path ->
                    MenuRow(Icons.Filled.Delete, BiosWords.short(path), "Your folder. A takes it off this list, the folder stays", destructive = true) {
                        folders = folders - path
                        BiosManager.setUserFolders(context, folders)
                    }
                }
            }
        }
    }
    var doomed by remember { mutableStateOf<List<BiosFound>>(emptyList()) }
    report?.let { BiosReportList(it, onDelete = if (allowed && busy == null) { files -> doomed = files } else null) }
    if (doomed.isNotEmpty()) BiosDeleteDialog(doomed, onDelete = {
        val files = doomed; doomed = emptyList()
        job("Deleting") { r -> BiosWords.deleted(com.shelf.launcher.data.BiosEngine.delete(r, files)) }
    }, onDismiss = { doomed = emptyList() })
    if (picking) FolderBrowserDialog(
        startPath = "/storage/emulated/0",
        title = "Where are your BIOS files?",
        onSelect = { path ->
            folders = folders + path
            BiosManager.setUserFolders(context, folders)
            picking = false
        },
        onDismiss = { picking = false }
    )
}

/** The verification list: a row per console, then what is wrong, double or not needed. A opens a row. */
@Composable
internal fun BiosReportList(r: BiosReport, onDelete: ((List<BiosFound>) -> Unit)? = null) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Spacer(Modifier.height(4.dp))
        r.statuses.groupBy { it.target.platform }.entries.sortedWith(compareBy({ e -> e.value.all { it.ready } }, { ConsoleNames.label(it.key) })).forEach { (platform, list) ->
            val bad = list.any { !it.ready }
            val some = list.any { it.have > 0 }
            BiosRow(
                if (bad) Icons.Filled.Error else if (some) Icons.Filled.CheckCircle else Icons.Filled.Info, ConsoleNames.label(platform),
                list.joinToString("\n") { "${it.target.emulator}: ${BiosWords.state(it)}" }, if (bad) Ds.danger else if (some) Ds.success else null
            ) { list.forEach { BiosStatusLines(it) } }
        }
        if (r.wrong.isNotEmpty()) BiosRow(Icons.Filled.Warning, "Files that are not right: ${r.wrong.size}", "They have a BIOS file's name but not its content. They are never used.", Ds.warning) {
            BiosDeletable(r.wrong, { it.note }, "✕", Ds.danger, all = true, onDelete)
        }
        if (r.duplicates.isNotEmpty()) BiosRow(Icons.Filled.ContentCopy, "Duplicates: ${r.duplicates.size}", "The same content more than once in your own folders. One copy is enough.", null) {
            MutedNote("If an emulator is set to one of these folders, keep the copy in that folder.")
            r.duplicates.forEach { d ->
                Text(d.first().name, color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                BiosDeletable(d, { null }, "=", ShelfTheme.textMuted, all = false, onDelete)
            }
        }
        if (r.unneeded.isNotEmpty()) BiosRow(Icons.Filled.Folder, "Good files not needed here: ${r.unneeded.size}", "No emulator you have uses them for your consoles. An export takes them along.", null) {
            val sums = r.unneeded.map { it.sum.md5 }.toSet()
            BiosDeletable(r.found.filter { it.usable && it.sum.md5 in sums }.sortedBy { it.name.lowercase() }, { f -> f.name + ", " + f.platforms.joinToString(", ") { ConsoleNames.label(it) } },
                "✓", ShelfTheme.textMuted, all = true, onDelete)
        }
    }
}

@Composable
private fun BiosRow(icon: ImageVector, title: String, subtitle: String, mark: Color?, detail: @Composable () -> Unit) {
    var open by remember(title) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        MenuRow(icon, title, subtitle, tint = mark) { open = !open }
        if (open) Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { detail() }
    }
}

/** Files you may want gone: a row each (A asks, then deletes), what has to stay as a plain line with the reason. */
@Composable
private fun BiosDeletable(files: List<BiosFound>, what: (BiosFound) -> String?, mark: String, color: Color, all: Boolean, onDelete: ((List<BiosFound>) -> Unit)?) {
    val mine = files.filter { it.deletable }
    if (all && mine.size > 1 && onDelete != null) MenuRow(Icons.Filled.Delete, "Delete all ${mine.size}", "Asks first", destructive = true) { onDelete(mine) }
    files.forEach { f ->
        if (f.deletable && onDelete != null) MenuRow(Icons.Filled.Delete, f.source.name, listOfNotNull(what(f), f.source.shown, "A deletes it, asks first").joinToString("\n"), destructive = true) { onDelete(listOf(f)) }
        else BiosFileLine(mark, color, f.source.name, listOfNotNull(what(f), f.source.shown, BiosWords.stays(f)).joinToString("\n"))
    }
}

/** Keep is the first key: a double press of A deletes nothing. */
@Composable
internal fun BiosDeleteDialog(files: List<BiosFound>, onDelete: () -> Unit, onDismiss: () -> Unit) {
    ShelfDialog(Icons.Filled.Delete, if (files.size == 1) "Delete this BIOS file?" else "Delete these ${files.size} BIOS files?", "Deleted for good, there is no undo", onDismiss = onDismiss,
        footer = {
            androidx.compose.foundation.layout.Box(Modifier.initialFocus()) { Chip("Keep", accent = false) { onDismiss() } }
            Spacer(Modifier.width(8.dp))
            Chip(if (files.size == 1) "Delete the file" else "Delete ${files.size} files") { onDelete() }
        }) {
        MutedNote("Another handheld may still need them. Export as a zip first if you are not sure.")
        Spacer(Modifier.height(8.dp))
        files.forEach { Text(it.source.shown, color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, lineHeight = 17.sp) }
    }
}

@Composable
private fun BiosStatusLines(s: BiosStatus) {
    Text(s.target.emulator, color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    s.lines.filter { it.found != null }.forEach { l ->
        val f = l.found!!
        val sure = f.grade == BiosGrade.VERIFIED
        BiosFileLine(if (sure) "✓" else "?", if (sure) Ds.success else Ds.warning, l.slot.path, listOf(l.slot.what.takeIf { it != l.slot.base && it != f.note }, f.note, f.source.shown).filterNotNull().joinToString("\n"))
    }
    val gone = s.lines.filter { it.found == null }
    // (One region's file is enough: once one is there the others are extras, not gaps.)
    val must = gone.filter { !it.slot.optional && !s.ready }
    must.forEach { BiosFileLine("✕", Ds.danger, it.slot.path, it.slot.what) }
    (gone - must.toSet()).takeIf { it.isNotEmpty() }?.let { rest -> BiosFileLine("–", ShelfTheme.textMuted, "Optional, not found", rest.joinToString("\n") { l -> l.slot.base + (l.slot.what.takeIf { it != l.slot.base }?.let { ": $it" } ?: "") }) }
    BiosWords.way(s)?.let { MutedNote(it) }
}

@Composable
private fun BiosFileLine(mark: String, color: Color, title: String, text: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(mark, color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(20.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, lineHeight = 16.sp)
            Text(text, color = ShelfTheme.textMuted, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}
