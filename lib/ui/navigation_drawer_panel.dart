import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

class NavigationDrawerPanel extends ConsumerWidget {
  const NavigationDrawerPanel({
    required this.extended,
    required this.screenIndex,
    required this.onDestinationSelected,
    required this.toggleExtended,
    required this.toggleAbout,
    super.key,
  });

  final bool extended;
  final int screenIndex;
  final ValueChanged<int> onDestinationSelected;
  final VoidCallback toggleExtended;
  final VoidCallback toggleAbout;

  List<NavigationRailDestination> destinations() => [
    buildDestination(Icons.sync_outlined, 'Sync account configs'),
    buildDestination(Icons.settings, 'Settings'),
  ];

  NavigationRailDestination buildDestination(IconData icon, String label) => NavigationRailDestination(
    padding: .all(2),
    icon: Icon(icon, size: 30),
    label: Padding(padding: .symmetric(horizontal: 10), child: Text(label)),
  );

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    return NavigationRail(
      minWidth: 30,
      extended: extended,
      selectedIndex: screenIndex,
      useIndicator: true,
      onDestinationSelected: onDestinationSelected,
      mainAxisAlignment: .start,
      leading: IconButton(alignment: .centerEnd, onPressed: toggleExtended, icon: Icon(Icons.menu, size: 30)),
      leadingAtTop: true,
      destinations: destinations(),
      trailing: Column(
        children: [
          IconButton(onPressed: toggleAbout, icon: Icon(Icons.info_outlined, size: 30)),
          IconButton(icon: Icon(Icons.account_circle, size: 30), onPressed: () {}),
          Padding(padding: .all(8)),
        ],
      ),
      trailingAtBottom: true,
    );
  }
}
