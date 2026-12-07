package com.gamevault.app.ui.navigation
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.gamevault.app.ui.screens.*
import com.gamevault.app.ui.viewmodel.GameVaultViewModel
private data class Dest(val route:String,val label:String,val icon:ImageVector)
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun GameVaultApp(vm:GameVaultViewModel=viewModel()){
 val nav=rememberNavController();val entry by nav.currentBackStackEntryAsState();val route=entry?.destination?.route
 val tabs=listOf(Dest("home","Catalogue",Icons.Default.Home),Dest("collection","Collection",Icons.Default.VideoLibrary),Dest("upcoming","Sorties",Icons.Default.CalendarMonth),Dest("profile","Profil",Icons.Default.Person))
 Scaffold(topBar={if(route!="login"&&route!="register")TopAppBar(title={Text("GameVault")},actions={if(!vm.loggedIn)TextButton({nav.navigate("login")}){Text("Se connecter")}else IconButton({nav.navigate("profile")}){Icon(Icons.Default.Person,"Profil")}})},bottomBar={if(tabs.any{it.route==route})NavigationBar{tabs.forEach{d->NavigationBarItem(selected=route==d.route,onClick={nav.navigate(d.route){launchSingleTop=true;restoreState=true;popUpTo("home"){saveState=true}}},icon={Icon(d.icon,d.label)},label={Text(d.label)})}}}){pad->
  NavHost(navController=nav,startDestination="home",modifier=Modifier.padding(pad)){
   composable("home"){HomeScreen(vm){nav.navigate("detail/$it")}}
   composable("collection"){if(vm.loggedIn)CollectionScreen(vm)else ProtectedScreen{nav.navigate("login")}}
   composable("upcoming"){UpcomingScreen(vm)}
   composable("profile"){if(vm.loggedIn)ProfileScreen{vm.logout();nav.navigate("home"){popUpTo("home"){inclusive=true}}}else ProtectedScreen{nav.navigate("login")}}
   composable("login"){LoginScreen(vm::login,{nav.navigate("home"){popUpTo("login"){inclusive=true}}},{nav.navigate("register")},{nav.navigate("home"){popUpTo("login"){inclusive=true}}})}
   composable("register"){RegisterScreen(onCreated={nav.popBackStack("login",false)},onBack={nav.popBackStack()})}
   composable("detail/{id}",arguments=listOf(navArgument("id"){type=NavType.IntType})){b->DetailScreen(b.arguments?.getInt("id")?:0,vm,{nav.popBackStack()}){id->if(vm.loggedIn)nav.navigate("add/$id")else nav.navigate("login")}}
   composable("add/{id}",arguments=listOf(navArgument("id"){type=NavType.IntType})){b->AddCollectionScreen(b.arguments?.getInt("id")?:0,vm,{nav.navigate("collection"){popUpTo("home")}},nav::popBackStack)}
  }
 }
}
