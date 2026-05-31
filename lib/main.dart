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
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(style: TextStyle(color: Colors.red), "Cancelled"),
          ),
        );
        return -1;
      }

      ScaffoldMessenger.of(
        context,
      ).showSnackBar(SnackBar(content: Text("Backup made")));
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
              decoration: BoxDecoration(
                color: Theme.of(context).colorScheme.inversePrimary,
                borderRadius: BorderRadius.all(Radius.circular(10)),
                border: Border.all(color: Colors.black, width: 2.0),
              ),
              margin: EdgeInsets.all(25),
              padding: EdgeInsets.all(25),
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
                decoration: BoxDecoration(
                  color: Theme.of(context).colorScheme.inversePrimary,
                  borderRadius: BorderRadius.all(Radius.circular(10)),
                  border: Border.all(color: Colors.black, width: 2.0),
                ),
                margin: EdgeInsets.all(25),
                padding: EdgeInsets.all(25),
                child: Column(
                  children: [
                    Column(
                      spacing: 20,
                      children: [
                        Row(
                          children: [
                            Text("Account"),
                            DropdownMenu(
                              dropdownMenuEntries: [
                                DropdownMenuEntry(
                                  label: "$accountId",
                                  value: "$accountId",
                                ),
                              ],
                            ),
                          ],
                        ),
                        Row(
                          children: [
                            Text("Game"),
                            DropdownMenu(
                              dropdownMenuEntries: [
                                DropdownMenuEntry(
                                  label: "$gameId",
                                  value: "$gameId",
                                ),
                              ],
                            ),
                          ],
                        ),
                      ],
                    ),
                    GestureDetector(
                      onTap: () {
                        ScaffoldMessenger.of(context).showSnackBar(
                          SnackBar(content: Text("Accounts linked")),
                        );
                      },
                      child: Container(
                        decoration: BoxDecoration(
                          border: Border.all(
                            width: 2.0,
                            color: const Color(0xFFFFFFFF),
                          ),
                          color: Theme.of(context).colorScheme.inversePrimary,
                        ),
                        margin: EdgeInsetsDirectional.only(top: 30),
                        padding: EdgeInsetsDirectional.all(10),
                        child: Row(
                          spacing: 20,
                          children: [
                            Text("Link accounts"),
                            Icon(Icons.add_link_outlined),
                          ],
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ],
      ),

      floatingActionButton: FloatingActionButton(
        onPressed: backupSelector,
        tooltip: 'Backup',
        backgroundColor: Colors.amber,
        child: Icon(Icons.backup),
      ),
    );
  }
}
