package com.tajer.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tajer.data.CatalogItemRecord
import com.tajer.data.ItemCatalogRepository
import com.tajer.data.isNonNegativeDecimal
import com.tajer.data.newLocalItemId

private val Navy = Color(0xFF10294B)
private val Teal = Color(0xFF079B98)
private val Canvas = Color(0xFFF3F6FA)
private val Amber = Color(0xFFF2A52B)

private data class Module(val id: String, val title: String, val icon: String)
private const val LOCAL_ORGANIZATION_ID = "local-organization"

private val modules = listOf(
    Module("home", "الرئيسية", "⌂"),
    Module("items", "الأصناف والوحدات", "▦"),
    Module("warehouses", "المخازن والجرد", "▤"),
    Module("sales", "المبيعات ونقاط البيع", "▣"),
    Module("sales_returns", "مردودات المبيعات", "↶"),
    Module("purchases", "المشتريات", "▧"),
    Module("purchase_returns", "مردودات المشتريات", "↷"),
    Module("customers", "العملاء والتحصيل", "♙"),
    Module("suppliers", "الموردون والسداد", "♧"),
    Module("accounts", "الحسابات والقيود", "≋"),
    Module("cash", "الصناديق والبنوك", "▤"),
    Module("reports", "التقارير", "▥"),
    Module("users", "المستخدمون والصلاحيات", "⚙")
)

@Composable
fun App(itemRepository: ItemCatalogRepository) {
    var selected by remember { mutableStateOf("home") }
    val catalog = remember(itemRepository) {
        mutableStateListOf<CatalogItemRecord>().apply { addAll(itemRepository.list(LOCAL_ORGANIZATION_ID)) }
    }
    var search by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = lightColorScheme(primary = Navy, secondary = Teal, tertiary = Amber, background = Canvas, surface = Color.White)) {
        Surface(Modifier.fillMaxSize(), color = Canvas) {
            Row(Modifier.fillMaxSize()) {
                Column(Modifier.width(224.dp).fillMaxHeight().background(Navy).padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("TAJER", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("نظام التاجر", color = Color(0xFF8DE6DC), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    modules.forEach { module ->
                        val active = selected == module.id
                        TextButton(onClick = { selected = module.id }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(module.icon, color = if (active) Color.White else Color(0xFF9DB3CC))
                                Spacer(Modifier.width(10.dp))
                                Text(module.title, color = if (active) Color.White else Color(0xFFD4DFEB), fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text("تجزئة • جملة • توزيع", color = Color(0xFF8DE6DC), style = MaterialTheme.typography.labelMedium)
                    Text("نسخة تطويرية", color = Color(0xFF9DB3CC), style = MaterialTheme.typography.labelSmall)
                }
                Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("نظام التاجر", style = MaterialTheme.typography.headlineSmall, color = Navy, fontWeight = FontWeight.Bold)
                            Text("منصة موحدة لإدارة التجزئة والجملة والتوزيع", color = Color(0xFF64748B))
                        }
                        Text("● محلي", Modifier.background(Color(0xFFE0F5F2), RoundedCornerShape(18.dp)).padding(horizontal = 14.dp, vertical = 8.dp), color = Teal, style = MaterialTheme.typography.labelLarge)
                    }
                    when (selected) {
                        "home" -> Dashboard(catalog.count { it.isActive }) { selected = it }
                        "items" -> CatalogScreen(catalog, search, { search = it }, { showAdd = true }, { id ->
                            itemRepository.deactivate(LOCAL_ORGANIZATION_ID, id)
                            val index = catalog.indexOfFirst { it.id == id }
                            if (index >= 0) catalog[index] = catalog[index].copy(isActive = false)
                        })
                        else -> ModulePlaceholder(modules.first { it.id == selected })
                    }
                }
            }
        }
        if (showAdd) {
            AddItemDialog(onDismiss = { showAdd = false }, onSave = { row ->
                when {
                    catalog.any { it.sku.equals(row.sku, ignoreCase = true) } -> "رمز الصنف مستخدم بالفعل في هذه المؤسسة."
                    else -> runCatching {
                        itemRepository.save(row)
                        catalog.add(row)
                        showAdd = false
                    }.fold(onSuccess = { null }, onFailure = { "تعذر حفظ الصنف: ${it.message ?: "خطأ في قاعدة البيانات"}" })
                }
            })
        }
    }
}

@Composable
private fun Dashboard(itemCount: Int, navigate: (String) -> Unit) {
    Text("لوحة التحكم", style = MaterialTheme.typography.titleLarge, color = Navy, fontWeight = FontWeight.Bold)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MetricCard("الأصناف المسجلة", itemCount.toString(), "▦", Modifier.weight(1f))
        MetricCard("قنوات البيع", "3", "▣", Modifier.weight(1f))
        MetricCard("المخازن", "—", "▤", Modifier.weight(1f))
        MetricCard("حالة المزامنة", "غير مفعلة", "↻", Modifier.weight(1f))
    }
    Text("الوصول السريع", style = MaterialTheme.typography.titleMedium, color = Navy, fontWeight = FontWeight.Bold)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        QuickCard("إدارة الأصناف", "تعريف الصنف والوحدات والباركود", Modifier.weight(1f)) { navigate("items") }
        QuickCard("المبيعات", "فواتير التجزئة والجملة والتوزيع", Modifier.weight(1f)) { navigate("sales") }
        QuickCard("المخزون", "المخازن والتحويلات والجرد", Modifier.weight(1f)) { navigate("warehouses") }
    }
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("نموذج التشغيل المختلط", color = Navy, fontWeight = FontWeight.Bold)
            Text("ثلاث قنوات مترابطة: بيع التجزئة المباشر ونقاط البيع، أسعار وشروط الجملة، والتوزيع عبر المندوبين والفروع والمستودعات.")
            Text("لن نعرض أرقام مبيعات أو أرصدة تجريبية على أنها بيانات حقيقية.", color = Color(0xFF9A6500), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, icon: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(icon, color = Teal, style = MaterialTheme.typography.titleLarge)
            Text(value, color = Navy, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, color = Color(0xFF64748B), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun QuickCard(title: String, detail: String, modifier: Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, color = Navy, fontWeight = FontWeight.Bold)
            Text(detail, color = Color(0xFF64748B), style = MaterialTheme.typography.bodySmall)
            Text("فتح الوحدة ←", color = Teal, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun CatalogScreen(catalog: List<CatalogItemRecord>, search: String, onSearch: (String) -> Unit, onAdd: () -> Unit, onDeactivate: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
            Text("الأصناف والوحدات", color = Navy, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("دليل الأصناف الموحد لقنوات التجزئة والجملة والتوزيع", color = Color(0xFF64748B))
        }
        Button(onClick = onAdd) { Text("+ صنف جديد") }
    }
    androidx.compose.material3.OutlinedTextField(search, onSearch, Modifier.fillMaxWidth(), label = { Text("بحث بالاسم أو رمز الصنف") }, singleLine = true)
    Card(Modifier.fillMaxWidth().height(420.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("رمز الصنف", fontWeight = FontWeight.Bold)
                Text("اسم الصنف", fontWeight = FontWeight.Bold)
                Text("الوحدة / السعر", fontWeight = FontWeight.Bold)
                Text("الحالة", fontWeight = FontWeight.Bold)
            }
            val visible = catalog.withIndex().filter { (_, item) -> item.isActive && (search.isBlank() || item.name.contains(search, true) || item.sku.contains(search, true)) }
            if (visible.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(if (catalog.isEmpty()) "لا توجد أصناف بعد. ابدأ بإضافة أول صنف." else "لا توجد نتائج مطابقة.", color = Color(0xFF64748B))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(visible) { indexed ->
                        val item = indexed.value
                        Row(Modifier.fillMaxWidth().background(Canvas, RoundedCornerShape(8.dp)).padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(item.sku, color = Navy)
                            Text(item.name, color = Navy)
                            Text(item.unitName + " • " + (item.salePrice ?: "—"), color = Color(0xFF475569))
                            TextButton(onClick = { onDeactivate(item.id) }) { Text("تعطيل", color = Color(0xFFB45309)) }
                        }
                    }
                }
            }
        }
    }
    Text("الأصناف محفوظة محلياً في SQLite على هذا الجهاز. المشاركة بين الأجهزة والمزامنة السحابية لم تُفعّلا بعد.", color = Color(0xFF9A6500), style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun AddItemDialog(onDismiss: () -> Unit, onSave: (CatalogItemRecord) -> String?) {
    var sku by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("حبة") }
    var barcode by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة صنف جديد") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.OutlinedTextField(sku, { sku = it }, label = { Text("رمز الصنف / SKU") }, singleLine = true)
                androidx.compose.material3.OutlinedTextField(name, { name = it }, label = { Text("اسم الصنف") }, singleLine = true)
                androidx.compose.material3.OutlinedTextField(unit, { unit = it }, label = { Text("الوحدة الأساسية") }, singleLine = true)
                androidx.compose.material3.OutlinedTextField(barcode, { barcode = it }, label = { Text("الباركود (اختياري)") }, singleLine = true)
                androidx.compose.material3.OutlinedTextField(price, { price = it }, label = { Text("سعر البيع الأولي") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                if (error.isNotBlank()) Text(error, color = Color(0xFFB91C1C))
            }
        },
        confirmButton = {
            Button(onClick = {
                if (sku.isBlank() || name.isBlank() || unit.isBlank()) error = "الرمز والاسم والوحدة حقول مطلوبة"
                else if (price.isNotBlank() && !isNonNegativeDecimal(price.trim())) error = "أدخل سعراً عشرياً غير سالب، وبحد أقصى 4 منازل عشرية"
                else {
                    val result = onSave(CatalogItemRecord(
                        id = newLocalItemId(),
                        organizationId = LOCAL_ORGANIZATION_ID,
                        sku = sku.trim(),
                        name = name.trim(),
                        unitName = unit.trim(),
                        barcode = barcode.trim().ifBlank { null },
                        salePrice = price.trim().ifBlank { null },
                        isActive = true,
                    ))
                    if (result != null) error = result
                }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun ModulePlaceholder(module: Module) {
    Card(Modifier.fillMaxSize(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(module.icon + "  " + module.title, style = MaterialTheme.typography.headlineSmall, color = Navy, fontWeight = FontWeight.Bold)
            Text("تم إدراج هذه الوحدة ضمن نطاق نظام التاجر للنشاط المختلط.", color = Color(0xFF475569))
            Text("سيتم تنفيذ سير العمل وقاعدة البيانات والقيود والصلاحيات الخاصة بها قبل تفعيلها للاستخدام.", color = Color(0xFF9A6500))
            Text("لا توجد عمليات تجارية مفعلة في هذه الوحدة حالياً.", color = Color(0xFF64748B))
        }
    }
}
