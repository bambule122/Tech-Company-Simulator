package com.mmoforge.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.floor
import kotlin.random.Random

private val BG=Color(0xFF10151A)
private val PANEL=Color(0xFF1B242B)
private val PANEL2=Color(0xFF26333A)
private val GREEN=Color(0xFFB8E477)
private val MUTED=Color(0xFF9BAEB2)
private val WHITE=Color(0xFFEAF1E9)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  setContent { MaterialTheme(colorScheme=darkColorScheme(primary=GREEN,background=BG,surface=PANEL)){ GameRoot() } }
 }
}

data class Tile(val kind:String="Grass",val objectName:String="",val level:Int=1)
data class Content(val name:String,val kind:String,val level:Int=1,val power:Int=10,val rarity:String="Common",val detail:String="")
data class Research(val name:String,val cost:Int,val days:Int,val description:String,val unlock:String)
data class Adventurer(val name:String,val role:String,var level:Int,var zone:String,var gold:Int)

private val researches=listOf(
 Research("Городское строительство",300,3,"Открывает города, таверны и торговцев.","Town"),
 Research("Торговля и аукцион",500,4,"Игроки смогут выставлять добычу и торговаться.","Auction"),
 Research("Сбор ресурсов",250,2,"Руды, травы, деревья и профессии собирателей.","Gathering"),
 Research("Подземелья",700,5,"Групповые PvE-подземелья с боссами.","Dungeon"),
 Research("Гильдии",900,6,"Игроки объединяются и ставят общие цели.","Guilds"),
 Research("Ремесло",650,5,"Рецепты, профессии и создание экипировки.","Crafting"),
 Research("Рейды",1400,8,"Крупные боссы и испытания для групп.","Raids"),
 Research("Арены PvP",1100,7,"Соревновательные бои и рейтинги.","Arena"),
 Research("Летающие маунты",1800,10,"Новые способы перемещения по миру.","Flying"),
 Research("Мировые события",1200,7,"Мировые боссы, вторжения и сезонные события.","WorldEvents"),
 Research("Расширения мира",2500,12,"Новые территории и повышение потолка уровней.","Expansions")
)

@Composable fun GameRoot(){
 var page by remember{mutableStateOf("Мир")}
 var day by remember{mutableIntStateOf(1)}
 var running by remember{mutableStateOf(true)}
 var online by remember{mutableIntStateOf(74)}
 var treasury by remember{mutableIntStateOf(12000)}
 var researchPoints by remember{mutableIntStateOf(420)}
 var researchActive by remember{mutableIntStateOf(-1)}
 var researchProgress by remember{mutableIntStateOf(0)}
 val unlocked= remember{ mutableStateListOf("Grass","Road","Water","Forest","Races","Classes","Items","Mobs","Quests") }
 val map= remember{ mutableStateListOf<Tile>().apply{repeat(144){i->add(Tile(when{ i%12==0||i%12==11->"Water";i in 0..11->"Water";i in 132..143->"Water";i%17==0->"Forest";else->"Grass"}))} } }
 var tool by remember{mutableStateOf("Grass")}
 var selectedTile by remember{mutableIntStateOf(65)}
 var mapMode by remember{mutableStateOf("Paint")}
 var dialog by remember{mutableStateOf("")}
 var editName by remember{mutableStateOf("")}
 var editDetail by remember{mutableStateOf("")}
 var editPower by remember{mutableStateOf("10")}
 var editLevel by remember{mutableStateOf("1")}
 var editRarity by remember{mutableStateOf("Common")}
 var selectedContent by remember{mutableIntStateOf(-1)}
 var notice by remember{mutableStateOf("Добро пожаловать в новую MMORPG. Постройте мир для первых искателей приключений.")}
 val items= remember{mutableStateListOf(Content("Iron Sword","Weapon",1,12,"Common","Одноручный меч"),Content("Apprentice Staff","Weapon",1,8,"Uncommon","Посох мага"),Content("Wolf Pelt","Material",2,2,"Common","Материал для ремесла"),Content("Healing Potion","Consumable",1,25,"Common","Восстанавливает здоровье"))}
 val mobs= remember{mutableStateListOf(Content("Forest Wolf","Beast",3,18,"Common","Быстрый хищник"),Content("Bandit","Humanoid",5,32,"Uncommon","Враждебный разбойник"),Content("Ancient Treant","Boss",12,180,"Epic","Босс лесной чащи"))}
 val races= remember{mutableStateListOf(Content("Human","Race",1,100,"Common","Универсальная раса"),Content("Elf","Race",1,105,"Rare","Ловкость и магия"),Content("Dwarf","Race",1,110,"Uncommon","Стойкость и ремесло"))}
 val classes= remember{mutableStateListOf(Content("Warrior","Tank",1,100,"Common","Танк и ближний бой"),Content("Mage","Damage",1,100,"Common","Магический урон"),Content("Priest","Healer",1,100,"Common","Лечение и поддержка"),Content("Ranger","Damage",1,100,"Common","Дальний бой"))}
 val quests= remember{mutableStateListOf(Content("First Hunt","Quest",1,50,"Common","Убейте 5 волков"),Content("Lost Supplies","Quest",4,100,"Uncommon","Найдите припасы каравана"))}
 val adventurers= remember{ mutableStateListOf(
  Adventurer("Aldric","Warrior",4,"Green Fields",34),Adventurer("Mira","Mage",7,"Whispering Woods",120),
  Adventurer("Thorin","Gatherer",5,"Green Fields",86),Adventurer("Selene","Explorer",9,"Old Ruins",240),
  Adventurer("Kael","Ranger",6,"Whispering Woods",95),Adventurer("Iris","Healer",8,"Green Fields",180)
 ) }
 LaunchedEffect(running){
  while(running){delay(4000);day++;online=(online+Random.nextInt(-5,12)).coerceAtLeast(0)
   treasury+=(online/4+Random.nextInt(10,45))
   adventurers.forEach{a->if(Random.nextInt(100)<65){a.level=(a.level+if(Random.nextInt(100)<12)1 else 0).coerceAtMost(60);a.gold+=Random.nextInt(1,12);a.zone=listOf("Green Fields","Whispering Woods","Old Ruins","Sol City").random()}}
   if(researchActive>=0){researchProgress++;if(researchProgress>=researches[researchActive].days){unlocked.add(researches[researchActive].unlock);notice="Исследование завершено: ${researches[researchActive].name}";researchActive=-1;researchProgress=0}}
  }
 }
 val nav=listOf("Мир","Строительство","Контент","Исследования","Игроки","Подземелья","Управление")
 Scaffold(containerColor=BG,bottomBar={Row(Modifier.fillMaxWidth().background(PANEL).horizontalScroll(rememberScrollState()).padding(4.dp),horizontalArrangement=Arrangement.spacedBy(3.dp)){
  nav.forEach{n->Text(n,color=if(page==n)GREEN else MUTED,fontSize=10.sp,fontWeight=if(page==n)FontWeight.Bold else FontWeight.Normal,modifier=Modifier.background(if(page==n)PANEL2 else Color.Transparent,RoundedCornerShape(10.dp)).clickable{page=n}.padding(horizontal=11.dp,vertical=13.dp))}
 }}){pad->
  Column(Modifier.fillMaxSize().padding(pad)){
   Row(Modifier.fillMaxWidth().background(PANEL).padding(horizontal=14.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){
    Column(Modifier.weight(1f)){Text("MMO FORGE",color=GREEN,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp);Text("ЭЛДОРИЯ  •  День $day",color=WHITE,fontSize=18.sp,fontWeight=FontWeight.Bold)}
    Column(horizontalAlignment=Alignment.End){Text("● ${if(running)"LIVE" else "PAUSED"}",color=if(running)GREEN else Color(0xFFFFB86B),fontSize=10.sp);Text("$online в сети",color=MUTED,fontSize=11.sp)}
   }
   when(page){
    "Мир"->WorldScreen(map,selectedTile,{selectedTile=it},tool,{tool=it},unlocked,notice,online,treasury)
    "Строительство"->BuildScreen(map,tool,{tool=it},selectedTile,{selectedTile=it},unlocked){notice=it}
    "Контент"->ContentScreen(items,mobs,races,classes,quests,unlocked,{kind->dialog=kind;editName="";editDetail="";editPower="10";editLevel="1";editRarity="Common";selectedContent=-1},{kind,index->val list=when(kind){"Предметы"->items;"Мобы"->mobs;"Расы"->races;"Классы"->classes;else->quests};if(index in list.indices){val c=list[index];selectedContent=index;dialog=kind;editName=c.name;editDetail=c.detail;editPower=c.power.toString();editLevel=c.level.toString();editRarity=c.rarity}})
    "Исследования"->ResearchScreen(researches,unlocked,researchPoints,treasury,researchActive,researchProgress,{i,cost->if(researchActive<0&&researchPoints>=cost){researchPoints-=cost;researchActive=i;researchProgress=0;notice="Начато исследование: ${researches[i].name}"}else notice="Недостаточно очков исследований или уже идёт проект."})
    "Игроки"->PlayersScreen(adventurers,online)
    "Подземелья"->DungeonScreen(unlocked,notice){notice=it}
    else->ManagementScreen(running,{running=!running},online,treasury,researchPoints,{treasury+=it},{researchPoints+=it},notice)
   }
  }
 }
 if(dialog.isNotBlank()){
  val title=dialog
  AlertDialog(onDismissRequest={dialog=""},containerColor=PANEL,title={Text(if(selectedContent>=0)"Редактор: $title" else "Создать: $title",color=WHITE)},
   text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
    EditLine("Название",editName){editName=it};EditLine("Описание / способности",editDetail){editDetail=it}
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Column(Modifier.weight(1f)){EditLine("Уровень",editLevel){editLevel=it.filter(Char::isDigit)}};Column(Modifier.weight(1f)){EditLine("Сила / значение",editPower){editPower=it.filter(Char::isDigit)}}}
    Text("Редкость",color=MUTED,fontSize=11.sp)
    Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){listOf("Common","Uncommon","Rare","Epic","Legendary").forEach{r->Text(r.take(3),color=if(editRarity==r)GREEN else MUTED,fontSize=9.sp,modifier=Modifier.background(if(editRarity==r)PANEL2 else BG,RoundedCornerShape(7.dp)).clickable{editRarity=r}.padding(7.dp))}}
   }},
   confirmButton={TextButton(onClick={
    val c=Content(editName.ifBlank{"Unnamed"},when(title){"Предметы"->"Item";"Мобы"->"Mob";"Расы"->"Race";"Классы"->"Class";else->"Quest"},editLevel.toIntOrNull()?:1,editPower.toIntOrNull()?:10,editRarity,editDetail)
    val list=when(title){"Предметы"->items;"Мобы"->mobs;"Расы"->races;"Классы"->classes;else->quests}
    if(selectedContent>=0&&selectedContent in list.indices)list[selectedContent]=c else list.add(c)
    notice="Сохранено: ${c.name}";dialog=""
   }){Text("Сохранить",color=GREEN)}},dismissButton={TextButton(onClick={dialog=""}){Text("Отмена")}}
  )
 }
}
@Composable fun WorldScreen(map:List<Tile>,selected:Int,onSelect:(Int)->Unit,tool:String,onTool:(String)->Unit,unlocked:List<String>,notice:String,online:Int,gold:Int){
 LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(12.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
  item{Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Column{Text("ОТКРЫТЫЙ МИР",color=WHITE,fontSize=19.sp,fontWeight=FontWeight.Bold);Text("Остров Альдарион • 12 × 12 тайлов",color=MUTED,fontSize=10.sp)};Text("☀ День",color=GREEN,fontSize=11.sp)}}
  item{Card(colors=CardDefaults.cardColors(containerColor=PANEL),shape=RoundedCornerShape(15.dp)){Column(Modifier.padding(8.dp)){
   Text("КАРТА МИРА  •  ВЫБЕРИТЕ ТАЙЛ",color=GREEN,fontSize=10.sp,fontWeight=FontWeight.Bold)
   WorldMap(map,selected,onSelect,Modifier.fillMaxWidth().aspectRatio(1f))
   Text("Нажмите на клетку, чтобы выбрать участок. Меняйте инструмент во вкладке «Строительство».",color=MUTED,fontSize=10.sp)
  }}}
  item{Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){MiniStat("Игроки",online.toString(),Modifier.weight(1f));MiniStat("Казна","$gold",Modifier.weight(1f));MiniStat("Открыто",unlocked.size.toString(),Modifier.weight(1f))}}
  item{Text("ПОСЛЕДНИЕ СОБЫТИЯ",color=GREEN,fontSize=10.sp,fontWeight=FontWeight.Bold)}
  item{InfoCard(notice)}
  item{Text("На карте можно размещать ландшафт, дороги, здания, точки сбора и лагеря монстров.",color=MUTED,fontSize=10.sp)}
 }
}
@Composable fun WorldMap(map:List<Tile>,selected:Int,onSelect:(Int)->Unit,modifier:Modifier=Modifier){
 Canvas(modifier.pointerInput(map.size){detectTapGestures{p->val cw=size.width/12f;val ch=size.height/12f;val x=floor(p.x/cw).toInt().coerceIn(0,11);val y=floor(p.y/ch).toInt().coerceIn(0,11);onSelect(y*12+x)}}){
  val cw=size.width/12f;val ch=size.height/12f
  map.forEachIndexed{i,t->val x=(i%12)*cw;val y=(i/12)*ch
   val color=when(t.kind){"Water"->Color(0xFF326D86);"Forest"->Color(0xFF356348);"Mountain"->Color(0xFF77766A);"Sand"->Color(0xFFB79A62);"Road"->Color(0xFF9A8060);"Town"->Color(0xFFB5A68B);"Dungeon"->Color(0xFF76566F);"Resource"->Color(0xFF7A9C55);"Mob"->Color(0xFF9C5148);"Inn"->Color(0xFFBA8D56);else->Color(0xFF638B50)}
   drawRect(color,Offset(x+1,y+1),Size(cw-2,ch-2))
   if(t.objectName.isNotBlank())drawCircle(Color.White.copy(alpha=.85f),cw*.12f,Offset(x+cw/2,y+ch/2))
   if(i==selected){drawRect(GREEN,Offset(x+1,y+1),Size(cw-2,ch-2),style=androidx.compose.ui.graphics.drawscope.Stroke(width=4f))}
  }
 }
}
@Composable fun BuildScreen(map:MutableList<Tile>,tool:String,onTool:(String)->Unit,selected:Int,onSelect:(Int)->Unit,unlocked:List<String>,onNotice:(String)->Unit){
 val tools=listOf("Grass","Water","Forest","Mountain","Sand","Road","Town","Inn","Resource","Mob","Dungeon")
 Column(Modifier.fillMaxSize().padding(12.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
  Text("РЕДАКТОР МИРА",color=WHITE,fontSize=19.sp,fontWeight=FontWeight.Bold);Text("Выберите инструмент и рисуйте прямо на карте.",color=MUTED,fontSize=11.sp)
  WorldMap(map,selected,onSelect,Modifier.fillMaxWidth().aspectRatio(1f))
  Text("ИНСТРУМЕНТЫ",color=GREEN,fontSize=10.sp,fontWeight=FontWeight.Bold)
  Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)){
   tools.forEach{t->val locked=(t=="Town"||t=="Inn")&&"Town" !in unlocked || t=="Resource"&&"Gathering" !in unlocked || t=="Dungeon"&&"Dungeon" !in unlocked
    Row(Modifier.fillMaxWidth().background(if(tool==t)PANEL2 else PANEL,RoundedCornerShape(9.dp)).clickable{if(!locked)onTool(t) else onNotice("Сначала изучите соответствующую технологию.")}.padding(11.dp),verticalAlignment=Alignment.CenterVertically){Text(if(locked)"🔒" else tileIcon(t),fontSize=17.sp);Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text(tileName(t),color=if(locked)MUTED else WHITE,fontSize=12.sp,fontWeight=FontWeight.Bold);Text(if(locked)"Требуется исследование" else "Выбрать инструмент",color=MUTED,fontSize=9.sp)};if(tool==t)Text("ВЫБРАНО",color=GREEN,fontSize=9.sp)}
   }
  }
  Button(onClick={if(selected in map.indices){map[selected]=Tile(tool);onNotice("Изменён тайл карты: ${tileName(tool)}")} },modifier=Modifier.fillMaxWidth()){Text("Разместить на выбранном тайле")}
 }
}
@Composable fun ContentScreen(items:List<Content>,mobs:List<Content>,races:List<Content>,classes:List<Content>,quests:List<Content>,unlocked:List<String>,onAdd:(String)->Unit,onEdit:(String,Int)->Unit){
 var category by remember{mutableStateOf("Предметы")}
 val cats=listOf("Предметы","Мобы","Расы","Классы","Задания")
 val data=when(category){"Предметы"->items;"Мобы"->mobs;"Расы"->races;"Классы"->classes;else->quests}
 Column(Modifier.fillMaxSize().padding(12.dp)){
  Text("РЕДАКТОР КОНТЕНТА",color=WHITE,fontSize=19.sp,fontWeight=FontWeight.Bold);Text("Создавайте игровые сущности и настраивайте их параметры.",color=MUTED,fontSize=10.sp)
  Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical=10.dp),horizontalArrangement=Arrangement.spacedBy(5.dp)){cats.forEach{Text(it,color=if(category==it)GREEN else MUTED,modifier=Modifier.background(if(category==it)PANEL2 else PANEL,RoundedCornerShape(8.dp)).clickable{category=it}.padding(10.dp),fontSize=10.sp)}}
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("$category • ${data.size}",color=GREEN,fontSize=11.sp);Text("Изменить параметры →",color=MUTED,fontSize=9.sp)}
  LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(7.dp),contentPadding=PaddingValues(vertical=8.dp)){
   items(data){c->Row(Modifier.fillMaxWidth().background(PANEL,RoundedCornerShape(11.dp)).clickable{onEdit(category,data.indexOf(c))}.padding(12.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(c.name,color=WHITE,fontSize=13.sp,fontWeight=FontWeight.Bold);Text(c.detail,color=MUTED,fontSize=10.sp);Text("Ур. ${c.level} • Сила ${c.power} • ${c.rarity}",color=GREEN,fontSize=9.sp)};Text("✎",color=GREEN,fontSize=18.sp)}}
  }
  Button(onClick={onAdd(category)},modifier=Modifier.fillMaxWidth()){Text("+ Создать: ${category.removeSuffix("ы").removeSuffix("и")}")}
 }
}
@Composable fun ResearchScreen(researches:List<Research>,unlocked:List<String>,points:Int,gold:Int,active:Int,progress:Int,onStart:(Int,Int)->Unit){
 LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
  item{Text("ДЕРЕВО ИССЛЕДОВАНИЙ",color=WHITE,fontSize=19.sp,fontWeight=FontWeight.Bold);Text("Инвестируйте очки исследований, чтобы открывать новые инструменты и системы.",color=MUTED,fontSize=10.sp)}
  item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){MiniStat("Очки науки",points.toString(),Modifier.weight(1f));MiniStat("Казна","$gold",Modifier.weight(1f))}}
  if(active>=0)item{InfoCard("Изучается: ${researches[active].name} • День $progress / ${researches[active].days}")}
  items(researches){r->val done=r.unlock in unlocked;val running=active>=0&&researches[active]==r
   Row(Modifier.fillMaxWidth().background(PANEL,RoundedCornerShape(12.dp)).padding(12.dp),verticalAlignment=Alignment.CenterVertically){
    Column(Modifier.weight(1f)){Text(if(done)"✓ ${r.name}" else r.name,color=if(done)GREEN else WHITE,fontSize=13.sp,fontWeight=FontWeight.Bold);Text(r.description,color=MUTED,fontSize=10.sp);Text("Стоимость: ${r.cost} очков • ${r.days} дней",color=GREEN,fontSize=9.sp)}
    if(done)Text("ОТКРЫТО",color=GREEN,fontSize=9.sp) else Button(enabled=active<0&&points>=r.cost,onClick={onStart(researches.indexOf(r),r.cost)}){Text(if(running)"..." else "Изучить",fontSize=10.sp)}
   }
  }
 }
}
@Composable fun PlayersScreen(players:List<Adventurer>,online:Int){
 LazyColumn(Modifier.fillMaxSize().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
  item{Text("ЖИВЫЕ ПРИКЛЮЧЕНЦЫ",color=WHITE,fontSize=19.sp,fontWeight=FontWeight.Bold);Text("$online игроков онлайн • автономная симуляция",color=MUTED,fontSize=10.sp)}
  item{Text("Игроки выбирают занятия, перемещаются по зонам, повышают уровни и накапливают золото.",color=MUTED,fontSize=11.sp)}
  items(players){p->Row(Modifier.fillMaxWidth().background(PANEL,RoundedCornerShape(10.dp)).padding(12.dp),verticalAlignment=Alignment.CenterVertically){Text("◉",color=GREEN,fontSize=20.sp);Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text(p.name,color=WHITE,fontSize=13.sp,fontWeight=FontWeight.Bold);Text("${p.role} • ${p.zone}",color=MUTED,fontSize=10.sp)};Column(horizontalAlignment=Alignment.End){Text("Ур. ${p.level}",color=GREEN,fontSize=11.sp);Text("${p.gold} зол.",color=MUTED,fontSize=9.sp)}}}
 }
}
@Composable fun DungeonScreen(unlocked:List<String>,notice:String,onNotice:(String)->Unit){
 LazyColumn(Modifier.fillMaxSize().padding(12.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
  item{Text("ПОДЗЕМЕЛЬЯ И РЕЙДЫ",color=WHITE,fontSize=19.sp,fontWeight=FontWeight.Bold);Text("Планируйте комнаты, противников, боссов и награды.",color=MUTED,fontSize=10.sp)}
  item{if("Dungeon" in unlocked)DungeonCard("Катакомбы забытого короля","5 игроков • 3 босса • Уровни 8–12",onNotice) else LockedCard("Катакомбы","Откройте исследование «Подземелья»")}
  item{if("Raids" in unlocked)DungeonCard("Логово древнего дракона","10 игроков • 1 рейдовый босс • Уровень 25",onNotice) else LockedCard("Рейд: Драконий трон","Откройте исследование «Рейды»")}
  item{if("Arena" in unlocked)DungeonCard("Арена испытаний","2v2 и 3v3 • Рейтинг",onNotice) else LockedCard("PvP-арена","Откройте исследование «Арены PvP»")}
  item{InfoCard(notice)}
 }
}
@Composable fun ManagementScreen(running:Boolean,onToggle:()->Unit,online:Int,gold:Int,points:Int,onGold:(Int)->Unit,onPoints:(Int)->Unit,notice:String){
 LazyColumn(Modifier.fillMaxSize().padding(12.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
  item{Text("УПРАВЛЕНИЕ MMORPG",color=WHITE,fontSize=19.sp,fontWeight=FontWeight.Bold);Text("Подписки, сервер, расходы и развитие проекта.",color=MUTED,fontSize=10.sp)}
  item{Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){MiniStat("Онлайн",online.toString(),Modifier.weight(1f));MiniStat("Казна",gold.toString(),Modifier.weight(1f));MiniStat("Наука",points.toString(),Modifier.weight(1f))}}
  item{Button(onClick=onToggle,modifier=Modifier.fillMaxWidth()){Text(if(running)"Приостановить мир" else "Запустить симуляцию")}}
  item{Text("ЭКОНОМИКА СЕРВЕРА",color=GREEN,fontSize=11.sp,fontWeight=FontWeight.Bold)}
  item{ActionLine("Продать подписки","Доход от активных игроков"){onGold(250)}}
  item{ActionLine("Выделить бюджет на исследования","Получить 100 очков науки"){onPoints(100)}}
  item{ActionLine("Стимулировать приток игроков","Рекламная кампания"){onGold(-100)}}
  item{Text("СОСТОЯНИЕ СЕРВЕРА",color=GREEN,fontSize=11.sp,fontWeight=FontWeight.Bold)}
  item{InfoCard("Сервер: ${if(running)"работает" else "приостановлен"} • Мир продолжает симулироваться только во время работы.")}
  item{InfoCard(notice)}
 }
}
@Composable fun EditLine(label:String,value:String,onChange:(String)->Unit){Column{Text(label,color=MUTED,fontSize=10.sp);BasicTextField(value,onChange,modifier=Modifier.fillMaxWidth().background(BG,RoundedCornerShape(8.dp)).padding(10.dp),singleLine=true,textStyle=androidx.compose.ui.text.TextStyle(color=WHITE,fontSize=13.sp),decorationBox={inner->if(value.isEmpty())Text("Введите...",color=MUTED,fontSize=12.sp);inner()})}}
@Composable fun MiniStat(label:String,value:String,modifier:Modifier=Modifier){Column(modifier.background(PANEL,RoundedCornerShape(10.dp)).padding(11.dp)){Text(label,color=MUTED,fontSize=9.sp);Text(value,color=WHITE,fontSize=17.sp,fontWeight=FontWeight.Bold)}}
@Composable fun InfoCard(text:String){Row(Modifier.fillMaxWidth().background(PANEL,RoundedCornerShape(10.dp)).padding(12.dp),verticalAlignment=Alignment.CenterVertically){Text("◆",color=GREEN);Spacer(Modifier.width(9.dp));Text(text,color=WHITE,fontSize=11.sp)}}
@Composable fun LockedCard(name:String,desc:String){Column(Modifier.fillMaxWidth().background(PANEL,RoundedCornerShape(10.dp)).padding(13.dp)){Text("🔒 $name",color=MUTED,fontWeight=FontWeight.Bold);Text(desc,color=MUTED,fontSize=10.sp)}}
@Composable fun DungeonCard(name:String,desc:String,onClick:(String)->Unit){Column(Modifier.fillMaxWidth().background(PANEL,RoundedCornerShape(10.dp)).padding(13.dp)){Text(name,color=WHITE,fontWeight=FontWeight.Bold);Text(desc,color=MUTED,fontSize=10.sp);Text("Настроить комнаты и добычу →",color=GREEN,fontSize=10.sp,modifier=Modifier.clickable{onClick("Открыт редактор: $name")}.padding(top=8.dp))}}
@Composable fun ActionLine(title:String,desc:String,onClick:()->Unit){Row(Modifier.fillMaxWidth().background(PANEL,RoundedCornerShape(10.dp)).clickable{onClick()}.padding(13.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(title,color=WHITE,fontSize=12.sp,fontWeight=FontWeight.Bold);Text(desc,color=MUTED,fontSize=10.sp)};Text("＋",color=GREEN,fontSize=20.sp)}}
private fun tileIcon(t:String)=when(t){"Water"->"≈";"Forest"->"♣";"Mountain"->"▲";"Sand"->"◇";"Road"->"━";"Town"->"⌂";"Inn"->"⌂";"Resource"->"✦";"Mob"->"♟";"Dungeon"->"▣";else->"■"}
private fun tileName(t:String)=when(t){"Grass"->"Трава";"Water"->"Вода";"Forest"->"Лес";"Mountain"->"Горы";"Sand"->"Песок";"Road"->"Дорога";"Town"->"Город";"Inn"->"Таверна";"Resource"->"Ресурсы";"Mob"->"Лагерь монстров";"Dungeon"->"Подземелье";else->t}
