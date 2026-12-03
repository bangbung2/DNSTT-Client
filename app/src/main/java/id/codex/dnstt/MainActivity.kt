package id.codex.dnstt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

data class Profile(
    val name: String, val mode: String, val host: String, val ns: String,
    val user: String, val pass: String, val pubKey: String, val port: String,
    val vless: String
) {
    fun json() = JSONObject().apply {
        put("name",name); put("mode",mode); put("host",host); put("ns",ns)
        put("user",user); put("pass",pass); put("pubKey",pubKey); put("port",port); put("vless",vless)
    }
    companion object {
        fun from(j: JSONObject) = Profile(j.optString("name"),j.optString("mode","DNSTT + SSH"),
            j.optString("host"),j.optString("ns"),j.optString("user"),j.optString("pass"),
            j.optString("pubKey"),j.optString("port","53"),j.optString("vless"))
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("profiles", MODE_PRIVATE)
        setContent {
            var profiles by remember {
                mutableStateOf(runCatching {
                    val a = JSONArray(prefs.getString("items","[]"))
                    List(a.length()) { Profile.from(a.getJSONObject(it)) }
                }.getOrDefault(emptyList()))
            }
            var selected by remember { mutableIntStateOf(0) }
            var showEditor by remember { mutableStateOf(false) }
            var editing by remember { mutableIntStateOf(-1) }
            var status by remember { mutableStateOf("DISCONNECTED") }
            var resolver by remember { mutableStateOf("1.1.1.1") }
            var dnsType by remember { mutableStateOf("Otomatis") }
            var transport by remember { mutableStateOf("UDP") }
            fun save(list: List<Profile>) {
                profiles = list
                prefs.edit().putString("items", JSONArray().apply { list.forEach { put(it.json()) } }.toString()).apply()
            }
            MaterialTheme(colorScheme = darkColorScheme()) {
                Scaffold(topBar = { TopAppBarCompat("DNSTT CLIENT · LITE") }) { pad ->
                    LazyColumn(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            Card {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("STATUS KONEKSI", style = MaterialTheme.typography.labelMedium)
                                    Text(status, style = MaterialTheme.typography.headlineMedium)
                                    Text("Pilih profil lalu hubungkan melalui engine tunnel.", style = MaterialTheme.typography.bodySmall)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = { status = "ENGINE BELUM TERPASANG" }, modifier = Modifier.weight(1f)) { Text("CONNECT") }
                                        OutlinedButton(onClick = { status = "DISCONNECTED" }, modifier = Modifier.weight(1f)) { Text("STOP") }
                                    }
                                }
                            }
                        }
                        item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("PROFIL SERVER", style = MaterialTheme.typography.titleMedium)
                            FilledTonalButton(onClick = { editing = -1; showEditor = true }) { Icon(Icons.Default.Add,null); Text("Tambah") }
                        } }
                        if (profiles.isEmpty()) item { Text("Belum ada profil. Tambahkan profil DNSTT / SSH atau V2Ray.") }
                        items(profiles.indices.toList()) { i ->
                            val p = profiles[i]
                            Card(onClick = { selected = i }) {
                                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(Modifier.weight(1f)) {
                                        Text(p.name, style = MaterialTheme.typography.titleMedium)
                                        Text("${p.mode} · ${p.host}", style = MaterialTheme.typography.bodySmall)
                                        if (i == selected) Text("DIPILIH", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                                    }
                                    IconButton(onClick = { editing = i; showEditor = true }) { Icon(Icons.Default.Edit,"Edit") }
                                    IconButton(onClick = { save(profiles.filterIndexed { ix, _ -> ix != i }); selected = 0 }) { Icon(Icons.Default.Delete,"Hapus") }
                                }
                            }
                        }
                        item { Divider(); Text("PENGATURAN DNS", style = MaterialTheme.typography.titleMedium) }
                        item { LabeledField("DNS Resolver", resolver) { resolver = it } }
                        item { DropdownSetting("DNS Type", dnsType, listOf("Otomatis","TXT","NULL","ST","FT","RX","VX","C","NS","CNAME","MX","SRV","S","A","AAAA","1F","1FT2")) { dnsType = it } }
                        item { DropdownSetting("Transport", transport, listOf("UDP")) { transport = it } }
                        item { Text("Profil tersimpan lokal di perangkat. Tidak ada sinkronisasi cloud.", style = MaterialTheme.typography.bodySmall) }
                    }
                }
                if (showEditor) {
                    val old = profiles.getOrNull(editing)
                    ProfileEditor(old, { p ->
                        val list = profiles.toMutableList()
                        if (editing >= 0) list[editing] = p else list.add(p)
                        save(list); selected = list.lastIndex; showEditor = false
                    }, { showEditor = false })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun TopAppBarCompat(title: String) { CenterAlignedTopAppBar(title = { Text(title) }) }

@Composable fun LabeledField(label: String, value: String, onChange: (String)->Unit, single: Boolean = true) {
    OutlinedTextField(value,onChange,Modifier.fillMaxWidth(),label={Text(label)},singleLine=single)
}
@Composable fun DropdownSetting(label:String, value:String, options:List<String>, onSelect:(String)->Unit) {
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded=open,onExpandedChange={open=it}) {
        OutlinedTextField(value,{ },Modifier.menuAnchor().fillMaxWidth(),readOnly=true,label={Text(label)},trailingIcon={ExposedDropdownMenuDefaults.TrailingIcon(open)})
        ExposedDropdownMenu(expanded=open,onDismissRequest={open=false}) {
            options.forEach { DropdownMenuItem(text={Text(it)},onClick={onSelect(it);open=false}) }
        }
    }
}
@Composable fun ProfileEditor(old: Profile?, onSave:(Profile)->Unit, onClose:()->Unit) {
    var name by remember { mutableStateOf(old?.name ?: "") }
    var mode by remember { mutableStateOf(old?.mode ?: "DNSTT + SSH") }
    var host by remember { mutableStateOf(old?.host ?: "") }
    var ns by remember { mutableStateOf(old?.ns ?: "") }
    var user by remember { mutableStateOf(old?.user ?: "") }
    var pass by remember { mutableStateOf(old?.pass ?: "") }
    var key by remember { mutableStateOf(old?.pubKey ?: "") }
    var port by remember { mutableStateOf(old?.port ?: "53") }
    var link by remember { mutableStateOf(old?.vless ?: "") }
    AlertDialog(onDismissRequest=onClose, title={Text(if(old==null) "Tambah Profil" else "Edit Profil")},
        text={ LazyColumn(verticalArrangement=Arrangement.spacedBy(6.dp), modifier=Modifier.heightIn(max=520.dp)) {
            item { DropdownSetting("Mode",mode,listOf("DNSTT + SSH","V2Ray / VLESS","V2Ray / VMess","V2Ray / Trojan")) { mode=it } }
            item { LabeledField("Nama profil",name) { name=it } }
            item { LabeledField("Host / Domain",host) { host=it } }
            item { LabeledField("DNS Nameserver",ns) { ns=it } }
            item { LabeledField("Username SSH",user) { user=it } }
            item { LabeledField("Password SSH",pass) { pass=it } }
            item { LabeledField("Public Key DNSTT",key) { key=it } }
            item { LabeledField("Port DNS / SSH",port) { port=it } }
            item { LabeledField("V2Ray URI (vless:// atau vmess://)", link, { link=it }, single=false) }
        } },
        confirmButton={ TextButton(onClick={ if(name.isNotBlank()) onSave(Profile(name,mode,host,ns,user,pass,key,port,link)) }) { Text("SIMPAN") } },
        dismissButton={ TextButton(onClick=onClose) { Text("BATAL") } })
}
