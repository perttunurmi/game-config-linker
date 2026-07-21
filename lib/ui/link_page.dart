import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

class LinkPage extends ConsumerStatefulWidget {
  const LinkPage({super.key});

  @override
  ConsumerState<LinkPage> createState() => _LinkPage();
}

class _LinkPage extends ConsumerState<LinkPage> {
  String help = '''Select your main account and the game you'd like to link the configurations for.
      
A new backup will be automatically created.''';

  @override
  Widget build(BuildContext context) {
    return Column(
      mainAxisAlignment: .start,
      children: [
        Padding(
          padding: .all(12),
          child: Text(softWrap: true, textAlign: .start, help),
        ),
        Spacer(flex: 1),
        Expanded(
          flex: 10,
          child: Column(
            children: [
              Padding(padding: .symmetric(vertical: 12)),
              DropdownMenu(width: 300, label: const Text('Main Account'), dropdownMenuEntries: []),
              Padding(padding: .symmetric(vertical: 12)),
              DropdownMenu(width: 300, label: const Text('Game'), dropdownMenuEntries: []),
              Padding(padding: .symmetric(vertical: 12)),
              OutlinedButton(
                onPressed: () {},
                child: Padding(
                  padding: .all(10),
                  child: Text('Link!', style: Theme.of(context).textTheme.titleLarge),
                ),
              ),
            ],
          ),
        ),
      ],
    );
  }
}
