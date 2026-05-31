import 'package:file_picker/file_picker.dart';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';
import 'package:path/path.dart' as p;
import 'backup.dart';

part 'main.g.dart';

@riverpod
String appTitle(Ref ref) {
  return 'Game Config Linker v2';
}

@riverpod
bool menuIsOpen(Ref ref) {
  return true;
}

@riverpod
String steamPath(Ref ref) {
  return p.join("C:", "Program Files (x86)", "Steam");
}

@riverpod
int accountId(Ref ref) {
  return 123127381823;
}

@riverpod
int gameId(Ref ref) {
  return 730;
}

void main() {
  runApp(ProviderScope(child: App()));
}

class App extends ConsumerWidget {
  const App({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final String title = ref.watch(appTitleProvider);

    return MaterialApp(
      title: title,
      themeMode: ThemeMode.system,
      theme: ThemeData(
        textTheme: TextTheme(bodyMedium: TextStyle(fontSize: 22)),
        colorScheme: .fromSeed(
          seedColor: Colors.amber,
          surface: Colors.blueGrey,
        ),
      ),
      home: const Home(),
    );
  }
}

class Home extends ConsumerWidget {
  const Home({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final String title = ref.watch(appTitleProvider);
    final String steamPath = ref.watch(steamPathProvider);
    final int accountId = ref.watch(accountIdProvider);
    final int gameId = ref.watch(gameIdProvider);

    Future<int> backupSelector() async {
      String? selectedDirectory = await FilePicker.getDirectoryPath(
        dialogTitle: "Where to save backup?",
        initialDirectory: p.join("C:"),
      );

      if (selectedDirectory == null) {
        return -1;
      }

      return 0;
    }

    return Scaffold(
      appBar: AppBar(
        backgroundColor: Theme.of(context).colorScheme.inversePrimary,
        primary: true,
        title: Text(style: Theme.of(context).textTheme.headlineLarge, title),
        centerTitle: true,
      ),
      body: Column(
        mainAxisAlignment: .start,
        children: [
          GestureDetector(
            onTap: () {
              FilePicker.pickFiles(initialDirectory: steamPath);
            },
            child: Container(
              margin: EdgeInsets.all(25),
              padding: EdgeInsets.all(25),
              color: Theme.of(context).colorScheme.inversePrimary,
              child: Column(
                children: [
                  Text(
                    "Path to Steam: (click to change)",
                    style: Theme.of(context).textTheme.headlineMedium,
                  ),
                  Text(
                    steamPath,
                    style: Theme.of(context).textTheme.headlineMedium,
                  ),
                ],
              ),
            ),
          ),
          Row(
            mainAxisAlignment: .center,
            spacing: 20,
            children: [
              Container(
                margin: EdgeInsets.all(25),
                padding: EdgeInsets.all(15),
                color: Theme.of(context).colorScheme.inversePrimary,
                child: DropdownButton(
                  items: [DropdownMenuItem(child: Text("$accountId"))],
                  onChanged: (value) {},
                ),
              ),
              Container(
                margin: EdgeInsets.all(25),
                padding: EdgeInsets.all(15),
                color: Theme.of(context).colorScheme.inversePrimary,
                child: DropdownButton(
                  items: [DropdownMenuItem(child: Text("GameID: $gameId"))],
                  onChanged: (value) {},
                ),
              ),
            ],
          ),
          Column(
            children: [
              Container(
                margin: EdgeInsets.all(25),
                padding: EdgeInsets.all(25),
                color: Theme.of(context).colorScheme.inversePrimary,
                child: Text("Link accounts"),
              ),
            ],
          ),
        ],
      ),

      floatingActionButton: FloatingActionButton(
        onPressed: backupSelector,
        tooltip: 'Backup',
        shape: BeveledRectangleBorder(),
        backgroundColor: Colors.amber,
        child: Icon(Icons.backup),
      ),
    );
  }
}
