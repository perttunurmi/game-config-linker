import 'package:fluent_ui/fluent_ui.dart';
import 'package:game_config_linker/ui/app/title_bar.dart';
import 'package:game_config_linker/ui/core/themes/color.dart';

class App extends StatefulWidget {
  const App({super.key});

  @override
  State<App> createState() => _AppState();
}

class _AppState extends State<App> {
  @override
  void initState() {
    // TODO: implement initState
    super.initState();
  }

  @override
  void dispose() {
    // TODO: implement dispose
    super.dispose();
  }

  static const appTitle = 'Config Manager';

  @override
  Widget build(BuildContext context) {
    return FluentApp(
      debugShowCheckedModeBanner: false,
      title: appTitle,
      themeMode: .system,
      theme: getLightTheme(),
      darkTheme: getDarkTheme(),
      home: NavigationView(
        titleBar: AppTitleBar(appTitle: appTitle),
        pane: NavigationPane(
          displayMode: PaneDisplayMode.compact,
          selected: 0,
          items: [
            PaneItem(
              title: Text('Home'),
              icon: WindowsIcon(WindowsIcons.home),
              trailing: Padding(padding: .symmetric(horizontal: 8), child: Text('See what\'s new')),
            ),
            PaneItemSeparator(thickness: 2),
          ],
          footerItems: <PaneItem>[
            PaneItem(
              title: Text('Settings'),
              icon: WindowsIcon(WindowsIcons.settings),
              trailing: Text(''),
            ),
          ],
        ),
      ),
    );
  }
}
