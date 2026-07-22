import 'package:fluent_ui/fluent_ui.dart';
import 'package:flutter/material.dart';
import 'package:game_config_linker/ui/core/ui/link_page.dart';
import 'package:game_config_linker/ui/nav_panel/view/navigation_drawer_panel.dart';

void main() => runApp(const App());

class App extends StatelessWidget {
  const App({super.key});

  @override
  Widget build(BuildContext context) {
    return FluentApp(
      debugShowCheckedModeBanner: false,
      title: 'Config Manager',
      themeMode: .system,
      theme: FluentThemeData(brightness: .dark),
      home: Main(),
    );
  }
}

class Main extends StatefulWidget {
  const Main({super.key});

  @override
  State<Main> createState() => _Main();
}

class _Main extends State<Main> {
  final GlobalKey<ScaffoldState> scaffoldKey = GlobalKey<ScaffoldState>();
  int screenIndex = 0;
  bool extended = false;
  bool showAbout = false;

  void handleScreenChanged(int selectedScreen) {
    setState(() {
      screenIndex = selectedScreen;
    });
  }

  void onTogglePressed() {
    setState(() {
      extended = !extended;
    });
  }

  void onDestinationSelected(int index) {
    setState(() {
      screenIndex = index;
    });
  }

  void onAboutPressed() {
    setState(() {
      showAbout = !showAbout;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      key: scaffoldKey,
      body: SafeArea(
        bottom: false,
        top: false,
        child: Row(
          children: <Widget>[
            NavigationDrawerPanel(
              extended: extended,
              screenIndex: screenIndex,
              onDestinationSelected: onDestinationSelected,
              toggleExtended: onTogglePressed,
              toggleAbout: onAboutPressed,
            ),
            const VerticalDivider(thickness: 1, width: 1),
            Expanded(child: LinkPage()),
          ],
        ),
      ),
    );
  }
}
