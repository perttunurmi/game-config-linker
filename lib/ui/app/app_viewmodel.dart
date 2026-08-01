import 'package:flutter/cupertino.dart';

class AppViewmodel extends ChangeNotifier {
  AppViewmodel();

  int _selectedIndex = 1;

  int get selectedPage => _selectedIndex;

  void setSelectedPage(int index) {
    _selectedIndex = index;
    notifyListeners();
  }
}
