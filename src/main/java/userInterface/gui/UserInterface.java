package userInterface.gui;

import configManager.App;
import utils.AccountNameResolver;
import utils.GameNameResolver;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class UserInterface {
  private static final JLabel fullpath =
      new JLabel(
          "Fullpath: "
              + App.getConfigPath()
              + "\\"
              + App.getAccountID()
              + "\\"
              + App.getGameID()
              + "\\");

  private static final JComboBox<AccountOption> accountComboBox = new JComboBox<>();
  private static final JComboBox<GameOption> gameComboBox = new JComboBox<>();

  public static void gui() {
    final JFrame frame = new JFrame("Config manager");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setSize(600, 200);
    frame.setResizable(false);

    initializeSelections();

    final JPanel menubar = menubar();
    final JPanel buttonArea = buttonArea();
    final JPanel panel = centerPanel();

    frame.getContentPane().add(BorderLayout.SOUTH, buttonArea);
    frame.getContentPane().add(BorderLayout.NORTH, menubar);
    frame.getContentPane().add(BorderLayout.CENTER, panel);
    frame.setVisible(true);
  }

  private static JPanel config() {
    final JPanel panel = new JPanel(new FlowLayout());
    final JLabel label = new JLabel("Path to config dir:");
    final JButton chooseButton = new JButton("Choose Directory");
    final JLabel pathLabel = new JLabel(App.getConfigPath());

    chooseButton.addActionListener(
        e -> {
          final JFileChooser chooser = new JFileChooser();
          chooser.setCurrentDirectory(new File(App.getConfigPath()));
          chooser.setDialogTitle("Select Steam userdata directory");
          chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
          chooser.setAcceptAllFileFilterUsed(false);

          if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            final String newPath = chooser.getSelectedFile().getAbsolutePath();
            App.setConfigPath(newPath);
            pathLabel.setText(newPath);
            App.setAccounts();
            refreshAccountOptions();
            ensureAccountSelection();
            refreshGameOptions();
            updateFullpathLabel();
          }
        });

    panel.add(label);
    panel.add(pathLabel);
    panel.add(chooseButton);

    return panel;
  }

  private static JPanel accountId() {
    final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    final JLabel label = new JLabel("Main account:");

    // Populate the combo box with account IDs
    refreshAccountOptions();
    ensureAccountSelection();
    refreshGameOptions();
    accountComboBox.setPreferredSize(new Dimension(280, 24));

    panel.add(label);
    panel.add(accountComboBox);

    accountComboBox.addActionListener(
        e -> {
          final AccountOption selected = (AccountOption) accountComboBox.getSelectedItem();
          if (selected != null) {
            App.setAccountID(selected.getId());
            refreshGameOptions();
            updateFullpathLabel();
          }
        });

    return panel;
  }

  private static JPanel gameId() {
    final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    final JLabel label = new JLabel("Game:");

    // Populate the combo box with game names
    refreshGameOptions();
    gameComboBox.setPreferredSize(new Dimension(280, 24));

    // Set the selected item to current game ID if it exists
    final String currentGameId = App.getGameID();
    if (currentGameId != null && !currentGameId.isEmpty()) {
      for (int i = 0; i < gameComboBox.getItemCount(); i++) {
        final GameOption option = gameComboBox.getItemAt(i);
        if (currentGameId.equals(option.getId())) {
          gameComboBox.setSelectedIndex(i);
          break;
        }
      }
    }

    panel.add(label);
    panel.add(gameComboBox);

    gameComboBox.addActionListener(
        e -> {
          final GameOption selected = (GameOption) gameComboBox.getSelectedItem();
          if (selected != null) {
            App.setGameID(selected.getId());
            updateFullpathLabel();
          }
        });

    return panel;
  }

  private static JPanel centerPanel() {
    final JPanel panel = new JPanel(new GridLayout(3, 1));

    panel.add(config());
    panel.add(accountId());
    panel.add(gameId());

    return panel;
  }

  /*
   * Creates the console area at the bottom of the window and
   * manages appending information to it
   */
  private static JPanel buttonArea() {
    final JPanel panel = new JPanel();

    final JPanel parent = new JPanel(new BorderLayout());
    parent.add(fullpath, BorderLayout.NORTH);
    parent.add(panel, BorderLayout.SOUTH);

    final JButton makeBackupButton = new JButton("Make backup");
    panel.add(makeBackupButton);
    makeBackupButton.addActionListener(
        e -> {
          App.backupAllConfigs();
          makeBackupButton.setEnabled(false);
        });

    final JButton removeBackupButton = new JButton("Remove backup");
    panel.add(removeBackupButton);
    removeBackupButton.addActionListener(
        e -> {
          App.removeOldBackups();
          makeBackupButton.setEnabled(true);
        });

    final JButton button = new JButton("Clone config");
    panel.add(button);
    button.addActionListener(
        e -> {
          App.linkConfigs();
        });

    return parent;
  }

  /*
   * Creates the menubar and handless the clicks
   */
  private static JPanel menubar() {
    final JPanel panel = new JPanel(new BorderLayout());

    final JMenuBar menubar = new JMenuBar();
    final JMenu menu1 = new JMenu("File");
    final JMenu menu2 = new JMenu("Help");
    menubar.add(menu1);
    menubar.add(menu2);
    final JMenuItem menu11 = new JMenuItem("Import config");
    final JMenuItem menu22 = new JMenuItem("Export config");
    menu1.add(menu11);
    menu1.add(menu22);

    menu11.setEnabled(false);
    menu22.setEnabled(false);

    menu11.addActionListener(e -> {});

    menu22.addActionListener(e -> {});

    panel.add(menubar, BorderLayout.SOUTH);

    return panel;
  }

  private static void updateFullpathLabel() {
    fullpath.setText(
            "Fullpath: "
                    + App.getConfigPath()
                    + "\\"
                    + App.getAccountID()
                    + "\\"
                    + App.getGameID()
                    + "\\");
  }

  private static String resolveAccountDisplayName(final String accountId) {
    return AccountNameResolver.resolveAccountName(accountId, App.getConfigPath());
  }

  private static String resolveGameDisplayName(final String gameId) {
    return GameNameResolver.resolveGameName(gameId, App.getConfigPath());
  }

  private static final class AccountOption {
    private final String id;
    private final String displayName;

    private AccountOption(final String id, final String displayName) {
      this.id = id;
      this.displayName = displayName;
    }

    private String getId() {
      return id;
    }

    @Override
    public String toString() {
      return displayName;
    }
  }

  private static final class GameOption {
    private final String id;
    private final String displayName;

    private GameOption(final String id, final String displayName) {
      this.id = id;
      this.displayName = displayName;
    }

    private String getId() {
      return id;
    }

    @Override
    public String toString() {
      return displayName;
    }
  }

  private static void refreshGameOptions() {
    gameComboBox.removeAllItems();
    final String[] gameIDs = App.getGameIDs();
    for (final String gameID : gameIDs) {
      gameComboBox.addItem(new GameOption(gameID, resolveGameDisplayName(gameID)));
    }
    ensureGameSelection();
  }

  private static void ensureGameSelection() {
    final String currentGameId = App.getGameID();
    if (currentGameId != null && !currentGameId.isEmpty()) {
      for (int i = 0; i < gameComboBox.getItemCount(); i++) {
        final GameOption option = gameComboBox.getItemAt(i);
        if (currentGameId.equals(option.getId())) {
          gameComboBox.setSelectedIndex(i);
          return;
        }
      }
    }

    if (gameComboBox.getItemCount() > 0) {
      final GameOption first = gameComboBox.getItemAt(0);
      gameComboBox.setSelectedIndex(0);
      App.setGameID(first.getId());
    }
  }

  private static void refreshAccountOptions() {
    accountComboBox.removeAllItems();
    final File[] accounts = App.getAccounts();
    if (accounts != null) {
      for (final File account : accounts) {
        final String accountId = account.getName();
        accountComboBox.addItem(new AccountOption(accountId, resolveAccountDisplayName(accountId)));
      }
    }
  }

  private static void ensureAccountSelection() {
    final String currentAccountId = App.getAccountID();
    if (currentAccountId != null && !currentAccountId.isEmpty()) {
      for (int i = 0; i < accountComboBox.getItemCount(); i++) {
        final AccountOption option = accountComboBox.getItemAt(i);
        if (currentAccountId.equals(option.getId())) {
          accountComboBox.setSelectedIndex(i);
          return;
        }
      }
    }

    if (accountComboBox.getItemCount() > 0) {
      final AccountOption first = accountComboBox.getItemAt(0);
      accountComboBox.setSelectedIndex(0);
      App.setAccountID(first.getId());
    }
  }

  private static void initializeSelections() {
    final File configDir = new File(App.getConfigPath());
    if (configDir.isDirectory()) {
      App.setAccounts();
    }
    refreshAccountOptions();
    ensureAccountSelection();
    refreshGameOptions();
  }
}
