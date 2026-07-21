import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:game_config_linker/ui/core/link_page.dart';
import 'package:game_config_linker/ui/core/navigation_drawer_panel.dart';

void main() => runApp(ProviderScope(child: App()));

class App extends ConsumerWidget {
  const App({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'Config Manager',
      themeMode: ThemeMode.system,
      theme: ThemeData(
        textTheme: TextTheme(bodyMedium: TextStyle(fontSize: 22)),
        colorScheme: .fromSeed(brightness: .dark, seedColor: Colors.indigo),
      ),
      home: Main(),
    );
  }
}

class Main extends ConsumerStatefulWidget {
  const Main({super.key});

  @override
  ConsumerState<Main> createState() => _Main();
}

class _Main extends ConsumerState<Main> {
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
