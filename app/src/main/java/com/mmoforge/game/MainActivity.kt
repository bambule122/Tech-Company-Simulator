package com.mmoforge.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

private val BG = Color(0xFF101722)
private val PANEL = Color(0xFF1B2736)
private val GREEN = Color(0xFF65D6B0)
private val MUTED = Color(0xFF9AABBD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = GREEN, background = BG, surface = PANEL)) { ForgeGame() } }
    }
}

data class Zone(val name: String, val level: Int, val online: Int, val danger: String)
data class Entry(val name: String, val detail: String)

@Composable
fun ForgeGame() {
    var page by remember { mutableStateOf("Обзор") }
    var day by remember { mutableIntStateOf(1) }
    var online by remember { mutableIntStateOf(1248) }
    var treasury by remember { mutableIntStateOf(125000) }
    var load by remember { mutableIntStateOf(38) }
    var running by remember { mutableStateOf(true) }
    var event by remember { mutableStateOf("Мир запущен. Игроки исследуют Элдорию.") }
    var newZone by remember { mutableStateOf("") }
    val zones = remember { mutableStateListOf(Zone("Зелёные равнины",1,462,"Низкая"), Zone("Шепчущий лес",5,318,"Средняя"), Zone("Пепельные пустоши",12,207,"Высокая"), Zone("Забытый север",20,84,"Экстремальная")) }
    val classes = remember { mutableStateListOf(Entry("Воин","Танк и ближний бой"),Entry("Маг","Урон и контроль"),Entry("Следопыт","Дальний бой и охота"),Entry("Жрец","Лечение и поддержка")) }
    val items = remember { mutableStateListOf(Entry("Стальной меч","Обычный • 120 золота"),Entry("Посох искр","Редкий • 480 золота"),Entry("Корона древних","Эпический • 2 400 золота"),Entry("Сердце дракона","Легендарный • 12 500 золота")) }
    val monsters = remember { mutableStateListOf(Entry("Лесной волк","Уровень 2 • Шепчущий лес"),Entry("Пещерный тролль","Уровень 9 • Пепельные пустоши"),Entry("Древний дракон","Уровень 25 • Забытый север")) }
    LaunchedEffect(running) {
        while (running) {
            delay(4000)
            day++
            online = (online + Random.nextInt(-8,25)).coerceAtLeast(0)
            treasury += online / 90 + Random.nextInt(-200,450)
            load = (25 + online / 45 + Random.nextInt(-5,7)).coerceIn(5,99)
            zones.indices.forEach { i -> zones[i] = zones[i].copy(online=(zones[i].online+Random.nextInt(-7,12)).coerceAtLeast(0)) }
            event = listOf("Игроки завершили новые задания.","Торговцы обновили ассортимент.","Гильдии исследуют подземелья.","На сервере спокойный день.").random()
        }
    }
    Scaffold(containerColor=BG,bottomBar={
        NavigationBar(containerColor=PANEL) {
            listOf("Обзор","Мир","Системы","Экономика","Сервер").forEach { p ->
                NavigationBarItem(selected=page==p,onClick={page=p},icon={
                    Icon(when(p){"Обзор"->Icons.Default.Dashboard;"Мир"->Icons.Default.Map;"Системы"->Icons.Default.AutoAwesome;"Экономика"->Icons.Default.Paid;else->Icons.Default.Dns},null)
                },label={Text(p,fontSize=10.sp)})
            }
        }
    }) { pad ->
        Column(Modifier.fillMaxSize().background(BG).padding(pad)) {
            Row(Modifier.fillMaxWidth().padding(18.dp),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text("MMO FORGE",color=GREEN,fontSize=12.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp); Text("Элдория",color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Bold) }
                Text(if(running)"● LIVE" else "Ⅱ PAUSE",color=GREEN,fontWeight=FontWeight.Bold)
            }
            when(page) {
                "Обзор" -> LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    item { Heading("ПАНЕЛЬ УПРАВЛЕНИЯ","Сводка вашего MMORPG-проекта") }
                    item { Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Metric("Онлайн",online.toString(),"игроков",Modifier.weight(1f));Metric("Казна","%,d".format(treasury),"золота",Modifier.weight(1f))} }
                    item { Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Metric("День",day.toString(),"симуляции",Modifier.weight(1f));Metric("Нагрузка","$load%","сервера",Modifier.weight(1f))} }
                    item { PanelCard { Text("СОСТОЯНИЕ СЕРВЕРА",color=MUTED,fontSize=11.sp); Spacer(Modifier.height(8.dp)); LinearProgressIndicator(progress={load/100f},modifier=Modifier.fillMaxWidth(),color=GREEN); Text(event,color=Color.White,modifier=Modifier.padding(top=10.dp)) } }
                    item { Button(onClick={running=!running},modifier=Modifier.fillMaxWidth()){Text(if(running)"Приостановить симуляцию" else "Продолжить симуляцию")} }
                    item { OutlinedButton(onClick={page="Мир"},modifier=Modifier.fillMaxWidth()){Text("Открыть редактор мира")} }
                }
                "Мир" -> LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    item { Heading("МИР И ЛОКАЦИИ","Создавайте зоны и распределяйте игроков") }
                    items(zones){z->PanelCard{Text(z.name,color=Color.White,fontWeight=FontWeight.Bold);Text("Уровень "+z.level+" • Опасность: "+z.danger,color=MUTED,fontSize=12.sp);Text(z.online.toString()+" игроков",color=GREEN)}}
                    item { PanelCard { Text("НОВАЯ ЛОКАЦИЯ",color=GREEN,fontWeight=FontWeight.Bold); OutlinedTextField(newZone,{newZone=it},label={Text("Название зоны")},modifier=Modifier.fillMaxWidth()); Button(onClick={if(newZone.isNotBlank()){zones.add(Zone(newZone,1,0,"Низкая"));event="Создана локация: "+newZone;newZone=""}},modifier=Modifier.fillMaxWidth()){Text("Создать зону")} } }
                }
                "Системы" -> LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    item { Heading("ИГРОВЫЕ СИСТЕМЫ","Классы, предметы, существа и контент") }
                    item { Text("КЛАССЫ ПЕРСОНАЖЕЙ",color=GREEN,fontWeight=FontWeight.Bold) }
                    items(classes){e->SimpleRow(e)}
                    item { OutlinedButton(onClick={classes.add(Entry("Новый класс "+(classes.size+1),"Настраиваемая роль"))},modifier=Modifier.fillMaxWidth()){Text("+ Добавить класс")} }
                    item { Divider(); Text("ПРЕДМЕТЫ И ДОБЫЧА",color=GREEN,fontWeight=FontWeight.Bold) }
                    items(items){e->SimpleRow(e)}
                    item { OutlinedButton(onClick={items.add(Entry("Новый предмет "+(items.size+1),"Обычный • 100 золота"))},modifier=Modifier.fillMaxWidth()){Text("+ Добавить предмет")} }
                    item { Divider(); Text("МОНСТРЫ И NPC",color=GREEN,fontWeight=FontWeight.Bold) }
                    items(monsters){e->SimpleRow(e)}
                    item { OutlinedButton(onClick={monsters.add(Entry("Новое существо "+(monsters.size+1),"Уровень 3 • Не назначено"))},modifier=Modifier.fillMaxWidth()){Text("+ Добавить существо")} }
                }
                "Экономика" -> LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    item { Heading("ЭКОНОМИКА МИРА","Казна, рынок и баланс валюты") }
                    item { Metric("Казна сервера","%,d".format(treasury),"золота",Modifier.fillMaxWidth()) }
                    item { Metric("Рыночная активность","%,d".format(online*12),"потенциальных сделок в день",Modifier.fillMaxWidth()) }
                    item { Button(onClick={treasury+=10000;event="В казну начислено 10 000 золота"},modifier=Modifier.fillMaxWidth()){Text("Начислить 10 000 золота")} }
                    item { Text("ПРЕДМЕТЫ НА РЫНКЕ",color=GREEN,fontWeight=FontWeight.Bold) }
                    items(items){SimpleRow(it)}
                }
                else -> LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    item { Heading("СЕРВЕР И АДМИНИСТРИРОВАНИЕ","Управление виртуальным игровым миром") }
                    item { PanelCard { Text("Основной игровой мир",color=Color.White,fontWeight=FontWeight.Bold); Text("Регион EU-West • Сезон 1 • День "+day,color=MUTED); Button(onClick={running=!running},modifier=Modifier.fillMaxWidth()){Text(if(running)"Остановить сервер" else "Запустить сервер")} } }
                    item { Metric("Текущий онлайн",online.toString(),"персонажей",Modifier.fillMaxWidth()) }
                    item { PanelCard { Text("Нагрузка ресурсов",color=Color.White); LinearProgressIndicator(progress={load/100f},modifier=Modifier.fillMaxWidth(),color=GREEN); Text("$load% • "+if(load>80)"Нужна оптимизация" else "Норма",color=MUTED) } }
                    item { PanelCard { Text("Журнал событий",color=GREEN); Text(event,color=Color.White) } }
                    item { Text("Сохранения и расширенная серверная архитектура — следующий этап разработки.",color=MUTED,fontSize=11.sp) }
                }
            }
        }
    }
}

@Composable fun Heading(title:String,subtitle:String){Column{Text(title,color=Color.White,fontSize=19.sp,fontWeight=FontWeight.Bold);Text(subtitle,color=MUTED,fontSize=12.sp)}}
@Composable fun PanelCard(content:@Composable ColumnScope.()->Unit){Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=PANEL),shape=RoundedCornerShape(16.dp)){Column(Modifier.padding(15.dp),content=content)}}
@Composable fun Metric(title:String,value:String,sub:String,modifier:Modifier=Modifier){Card(modifier,colors=CardDefaults.cardColors(containerColor=PANEL),shape=RoundedCornerShape(16.dp)){Column(Modifier.padding(14.dp)){Text(title,color=MUTED,fontSize=11.sp);Text(value,color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold);Text(sub,color=GREEN,fontSize=10.sp)}}}
@Composable fun SimpleRow(e:Entry){PanelCard{Text(e.name,color=Color.White,fontWeight=FontWeight.SemiBold);Text(e.detail,color=MUTED,fontSize=11.sp)}}
