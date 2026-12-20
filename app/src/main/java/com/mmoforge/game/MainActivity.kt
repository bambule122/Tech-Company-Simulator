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

private val Back = Color(0xFF111318)
private val Surface2 = Color(0xFF1B1F27)
private val Surface3 = Color(0xFF252B35)
private val Accent = Color(0xFFB7E36A)
private val TextDim = Color(0xFF9BA4B2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Back, surface = Surface2)) { MmoStudio() } }
    }
}

data class WorldZone(val name:String, val level:Int, val type:String, val population:Int, val description:String)
data class DesignItem(val name:String, val info:String, val rarity:String = "")

@Composable
fun MmoStudio() {
    var tab by remember { mutableStateOf("Мир") }
    var day by remember { mutableIntStateOf(1) }
    var online by remember { mutableIntStateOf(428) }
    var gold by remember { mutableIntStateOf(18420) }
    var running by remember { mutableStateOf(true) }
    var selectedZone by remember { mutableIntStateOf(0) }
    var notice by remember { mutableStateOf("Сервер запущен. Игроки входят в мир.") }
    var showCreate by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf("") }
    var draftLevel by remember { mutableStateOf("1") }
    var draftType by remember { mutableStateOf("Открытая зона") }
    var playerAction by remember { mutableStateOf("Все игроки") }
    val zones = remember { mutableStateListOf(
        WorldZone("Зелёные равнины",1,"Стартовая зона",126,"Безопасная область для новичков."),
        WorldZone("Сумрачный лес",8,"Открытый мир",98,"Лесные мобы, ресурсы и охотничьи задания."),
        WorldZone("Крепость пепла",18,"Подземелье",64,"Групповое испытание для подготовленных героев."),
        WorldZone("Драконий пик", thirty(), "Рейдовая зона",32,"Финальный босс и редкая добыча.")
    ) }
    val classes = remember { mutableStateListOf(
        DesignItem("Воин","Тяжёлая броня • ближний бой"),
        DesignItem("Маг","Мана • стихийный урон"),
        DesignItem("Следопыт","Ловкость • дальний бой"),
        DesignItem("Жрец","Лечение • поддержка")
    ) }
    val quests = remember { mutableStateListOf(
        DesignItem("Первые шаги","Поговорить с наставником"),
        DesignItem("Угроза леса","Победить 5 лесных волков"),
        DesignItem("Затерянный караван","Найти груз торговцев")
    ) }
    val loot = remember { mutableStateListOf(
        DesignItem("Стальной клинок","Урон +12","Обычный"),
        DesignItem("Посох искр","Сила магии +18","Редкий"),
        DesignItem("Кольцо древних","Критический шанс +5%","Эпический")
    ) }
    LaunchedEffect(running) {
        while (running) {
            delay(3500)
            day++
            online = (online + Random.nextInt(-12,22)).coerceAtLeast(0)
            gold = (gold + online / 18 + Random.nextInt(-30,90)).coerceAtLeast(0)
            zones.indices.forEach { i ->
                val z=zones[i]
                val delta=Random.nextInt(-5,8)
                zones[i]=z.copy(population=(z.population+delta).coerceAtLeast(0))
            }
            notice = listOf("Группа игроков победила мирового босса.","На аукцион выставлены редкие предметы.","Новые персонажи завершили обучение.","Гильдия начала прохождение подземелья.","Игроки спорят о балансе классов.").random()
        }
    }

    Scaffold(containerColor=Back, bottomBar={
        NavigationBar(containerColor=Surface2,contentColor=TextDim) {
            val tabs=listOf("Мир","Дизайн","Игроки","Экономика","Сервер")
            val icons=listOf(Icons.Default.Public,Icons.Default.Tune,Icons.Default.Groups,Icons.Default.Paid,Icons.Default.Dns)
            tabs.forEachIndexed { i,t ->
                NavigationBarItem(selected=tab==t,onClick={tab=t},icon={Icon(icons[i],null)},label={Text(t,fontSize=9.sp)},colors=NavigationBarItemDefaults.colors(selectedIconColor=Accent,selectedTextColor=Accent,indicatorColor=Surface3,unselectedIconColor=TextDim,unselectedTextColor=TextDim))
            }
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().background(Back).padding(padding)) {
            Row(Modifier.fillMaxWidth().padding(horizontal=18.dp, vertical=13.dp),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("MMO STUDIO",color=Accent,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp)
                    Text("Проект: ЭЛДОРИЯ",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold)
                }
                Column(horizontalAlignment=Alignment.End) {
                    Text(if(running) "● LIVE" else "Ⅱ PAUSED",color=if(running) Accent else Color(0xFFFFC46B),fontSize=11.sp,fontWeight=FontWeight.Bold)
                    Text("ДЕНЬ $day",color=TextDim,fontSize=10.sp)
                }
            }
            when(tab) {
                "Мир" -> LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    item { SectionTitle("КАРТА МИРА","Выберите регион для редактирования") }
                    item {
                        Card(colors=CardDefaults.cardColors(containerColor=Surface2),shape=RoundedCornerShape(18.dp)) {
                            Column(Modifier.padding(12.dp)) {
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                                    Text("КОНТИНЕНТ АЛЬДАР",color=Accent,fontSize=11.sp,fontWeight=FontWeight.Bold)
                                    Text("4 региона",color=TextDim,fontSize=10.sp)
                                }
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                    MapTile("Равнины","126",selectedZone==0,{selectedZone=0},Modifier.weight(1f),Color(0xFF425B43))
                                    MapTile("Лес","98",selectedZone==1,{selectedZone=1},Modifier.weight(1f),Color(0xFF315847))
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                    MapTile("Крепость","64",selectedZone==2,{selectedZone=2},Modifier.weight(1f),Color(0xFF66513F))
                                    MapTile("Пик","32",selectedZone==3,{selectedZone=3},Modifier.weight(1f),Color(0xFF55515F))
                                }
                                Text("Нажмите на регион, чтобы открыть его настройки.",color=TextDim,fontSize=10.sp,modifier=Modifier.padding(top=10.dp))
                            }
                        }
                    }
                    item {
                        val z=zones[selectedZone]
                        Card(colors=CardDefaults.cardColors(containerColor=Surface2),shape=RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                                Text("РЕДАКТОР РЕГИОНА",color=Accent,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                Text(z.name,color=Color.White,fontSize=19.sp,fontWeight=FontWeight.Bold)
                                Text(z.description,color=TextDim,fontSize=12.sp)
                                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                    Tag("Уровень ${z.level}")
                                    Tag(z.type)
                                }
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                                    Text("Виртуальные игроки",color=TextDim,fontSize=12.sp)
                                    Text(z.population.toString(),color=Accent,fontWeight=FontWeight.Bold)
                                }
                                OutlinedButton(onClick={showCreate=true},modifier=Modifier.fillMaxWidth()) { Icon(Icons.Default.Add,null); Spacer(Modifier.width(6.dp)); Text("Добавить регион") }
                            }
                        }
                    }
                    item { SectionTitle("МИРОВЫЕ СОБЫТИЯ","Что происходит в вашей MMORPG") }
                    item { EventCard(notice) }
                }
                "Дизайн" -> LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    item { SectionTitle("GAME DESIGN","Создавайте контент и игровые правила") }
                    item { DesignHeader("Классы персонажей",classes.size,"Роли, характеристики и способности") }
                    items(classes) { DesignRow(it.name,it.info,"Настроить") }
                    item { ActionButton("+ Создать класс") { classes.add(DesignItem("Новый класс ${classes.size+1}","Настройте характеристики и навыки")) } }
                    item { Divider(color=Surface3,modifier=Modifier.padding(vertical=5.dp)) }
                    item { DesignHeader("Задания и сюжет",quests.size,"Цепочки квестов и награды") }
                    items(quests) { DesignRow(it.name,it.info,"Изменить") }
                    item { ActionButton("+ Создать задание") { quests.add(DesignItem("Новое задание ${quests.size+1}","Новая цель и награда")) } }
                    item { Divider(color=Surface3,modifier=Modifier.padding(vertical=5.dp)) }
                    item { DesignHeader("Предметы и добыча",loot.size,"Редкость, характеристики и баланс") }
                    items(loot) { DesignRow(it.name,it.info,it.rarity) }
                    item { ActionButton("+ Создать предмет") { loot.add(DesignItem("Новый предмет ${loot.size+1}","Характеристики не заданы","Обычный")) } }
                    item { Divider(color=Surface3,modifier=Modifier.padding(vertical=5.dp)) }
                    item { DesignHeader("Подземелья и рейды",2,"Групповой PvE-контент") }
                    item { DesignRow("Крепость пепла","5 игроков • 3 босса • Уровень 18","Открыто") }
                    item { DesignRow("Сердце дракона","10 игроков • Рейдовый босс • Уровень 30","Открыто") }
                }
                "Игроки" -> LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    item { SectionTitle("СИМУЛЯЦИЯ ИГРОКОВ","Наблюдайте за поведением виртуального населения") }
                    item { Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { StatCard("ОНЛАЙН",online.toString(),Modifier.weight(1f)); StatCard("ВСЕГО СОЗДАНО",(online*7+860).toString(),Modifier.weight(1f)) } }
                    item { Text("ПОВЕДЕНИЕ ИГРОКОВ",color=Accent,fontSize=11.sp,fontWeight=FontWeight.Bold) }
                    item { listOf("Казуальные","Любители PvE","PvP-бойцы","Торговцы","Исследователи").forEachIndexed { i,n -> PlayerBehavior(n,listOf(42,25,14,11,8)[i]) } }
                    item { Text("АКТИВНОСТЬ ПО РЕГИОНАМ",color=Accent,fontSize=11.sp,fontWeight=FontWeight.Bold) }
                    items(zones) { z -> DesignRow(z.name,"${z.population} игроков • ${z.type}","Наблюдать") }
                    item { Text("События симуляции",color=Accent,fontSize=11.sp,fontWeight=FontWeight.Bold) }
                    item { EventCard(notice) }
                    item { ActionButton("Сгенерировать игровое событие") { notice="Событие: игроки организовали активность в столице." } }
                }
                "Экономика" -> LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    item { SectionTitle("ЭКОНОМИКА MMORPG","Валюта, торговля и баланс добычи") }
                    item { Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { StatCard("ЗОЛОТО В ОБОРОТЕ","%,d".format(gold),Modifier.weight(1f)); StatCard("СДЕЛКИ / ДЕНЬ",(online*3).toString(),Modifier.weight(1f)) } }
                    item { DesignHeader("Игровой рынок",3,"Цены и спрос виртуальных игроков") }
                    item { DesignRow("Стальной клинок","Средняя цена: 120 золота","Стабильно") }
                    item { DesignRow("Зелье лечения","Средняя цена: 18 золота","Высокий спрос") }
                    item { DesignRow("Руда","Средняя цена: 7 золота","Дефицит") }
                    item { DesignHeader("Источники золота",3,"Контроль инфляции") }
                    item { DesignRow("Задания","Награды за выполнение","Включено") }
                    item { DesignRow("Продажа добычи","Монстры и ресурсы","Включено") }
                    item { DesignRow("Награды за подземелья","Групповой контент","Включено") }
                    item { ActionButton("Добавить золото в экономику (+1 000)") { gold+=1000; notice="В экономику добавлено 1 000 золота." } }
                }
                else -> LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    item { SectionTitle("УПРАВЛЕНИЕ СЕРВЕРОМ","Публикация, производительность и настройки") }
                    item { Card(colors=CardDefaults.cardColors(containerColor=Surface2),shape=RoundedCornerShape(16.dp)) { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        Text("ELDORIA • REALM 01",color=Accent,fontWeight=FontWeight.Bold)
                        Text(if(running) "Сервер работает" else "Сервер остановлен",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold)
                        Text("Регион: Europe • Версия мира: 0.1.0 • День $day",color=TextDim,fontSize=11.sp)
                        Button(onClick={running=!running},modifier=Modifier.fillMaxWidth()) { Text(if(running) "Остановить симуляцию" else "Запустить симуляцию") }
                    } } }
                    item { StatCard("ТЕКУЩИЙ ОНЛАЙН",online.toString(),Modifier.fillMaxWidth()) }
                    item { Text("СОСТОЯНИЕ СИСТЕМ",color=Accent,fontSize=11.sp,fontWeight=FontWeight.Bold) }
                    item { HealthBar("CPU", (online/12+18).coerceIn(5,95)) }
                    item { HealthBar("Память", (online/15+22).coerceIn(5,95)) }
                    item { HealthBar("Сетевая нагрузка", (online/18+12).coerceIn(5,95)) }
                    item { DesignHeader("Журнал сервера",1,"Последнее событие симуляции") }
                    item { EventCard(notice) }
                    item { Text("Это автономная симуляция поведения MMORPG, а не подключение к реальному сетевому серверу.",color=TextDim,fontSize=10.sp) }
                }
            }
        }
    }

    if(showCreate) AlertDialog(
        onDismissRequest={showCreate=false},
        title={Text("Новый регион")},
        text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(draftName,{draftName=it},label={Text("Название")},singleLine=true)
            OutlinedTextField(draftLevel,{draftLevel=it.filter(Char::isDigit)},label={Text("Рекомендуемый уровень")},singleLine=true)
            Text("Тип региона",color=TextDim)
            listOf("Открытая зона","Стартовая зона","Подземелье","Рейдовая зона").forEach { t ->
                Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth().clickable { draftType=t }) {
                    RadioButton(selected=draftType==t,onClick={draftType=t})
                    Text(t,color=Color.White,fontSize=13.sp)
                }
            }
        }},
        confirmButton={TextButton(onClick={
            if(draftName.isNotBlank()) {
                zones.add(WorldZone(draftName,draftLevel.toIntOrNull()?:1,draftType,0,"Новый регион. Добавьте врагов, задания и награды."))
                selectedZone=zones.lastIndex
                draftName=""
                draftLevel="1"
                showCreate=false
                notice="Создан регион ${zones.last().name}."
            }
        }) { Text("Создать") }},
        dismissButton={TextButton(onClick={showCreate=false}) { Text("Отмена") }}
    )
}

private fun thirty() = 30

@Composable fun SectionTitle(title:String,subtitle:String) { Column { Text(title,color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold); Text(subtitle,color=TextDim,fontSize=11.sp) } }
@Composable fun MapTile(name:String,count:String,selected:Boolean,onClick:()->Unit,modifier:Modifier,color:Color) {
    Column(modifier.height(86.dp).background(if(selected) color else color.copy(alpha=.65f),RoundedCornerShape(12.dp)).clickable { onClick() }.padding(9.dp),verticalArrangement=Arrangement.SpaceBetween) {
        Text(name,color=Color.White,fontSize=12.sp,fontWeight=FontWeight.Bold)
        Text("$count игроков",color=Color.White.copy(alpha=.8f),fontSize=10.sp)
        if(selected) Text("ВЫБРАНО",color=Accent,fontSize=8.sp,fontWeight=FontWeight.Bold)
    }
}
@Composable fun Tag(label:String) { Text(label,color=Accent,fontSize=9.sp,modifier=Modifier.background(Surface3,RoundedCornerShape(20.dp)).padding(horizontal=9.dp, vertical=5.dp)) }
@Composable fun EventCard(message:String) { Card(colors=CardDefaults.cardColors(containerColor=Surface2),shape=RoundedCornerShape(14.dp)) { Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically) { Icon(Icons.Default.Bolt,null,tint=Accent); Spacer(Modifier.width(10.dp)); Text(message,color=Color.White,fontSize=12.sp) } } }
@Composable fun DesignHeader(title:String,count:Int,subtitle:String) { Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title,color=Color.White,fontWeight=FontWeight.Bold,fontSize=14.sp); Text(subtitle,color=TextDim,fontSize=10.sp) }; Tag("$count") } }
@Composable fun DesignRow(name:String,info:String,action:String) { Card(colors=CardDefaults.cardColors(containerColor=Surface2),shape=RoundedCornerShape(12.dp)) { Row(Modifier.fillMaxWidth().padding(13.dp),verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(name,color=Color.White,fontSize=13.sp,fontWeight=FontWeight.SemiBold); Text(info,color=TextDim,fontSize=10.sp) }; Text(action,color=Accent,fontSize=10.sp) } } }
@Composable fun ActionButton(label:String,onClick:()->Unit) { OutlinedButton(onClick=onClick,modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(12.dp)) { Text(label,color=Accent) } }
@Composable fun StatCard(label:String,value:String,modifier:Modifier=Modifier) { Card(modifier,colors=CardDefaults.cardColors(containerColor=Surface2),shape=RoundedCornerShape(14.dp)) { Column(Modifier.padding(14.dp)) { Text(label,color=TextDim,fontSize=9.sp,fontWeight=FontWeight.Bold); Text(value,color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold) } } }
@Composable fun PlayerBehavior(name:String,percent:Int) { Column(Modifier.fillMaxWidth().padding(vertical=4.dp)) { Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text(name,color=Color.White,fontSize=12.sp); Text("$percent%",color=Accent,fontSize=11.sp) }; LinearProgressIndicator(progress={percent/100f},modifier=Modifier.fillMaxWidth().height(5.dp),color=Accent,trackColor=Surface3) } }
@Composable fun HealthBar(name:String,value:Int) { Column(Modifier.fillMaxWidth().padding(vertical=4.dp)) { Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text(name,color=Color.White,fontSize=12.sp); Text("$value%",color=TextDim,fontSize=11.sp) }; LinearProgressIndicator(progress={value/100f},modifier=Modifier.fillMaxWidth().height(5.dp),color=Accent,trackColor=Surface3) } }
