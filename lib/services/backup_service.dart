class BackupService {
  final String source;
  final String backupDirectory;

  const BackupService(this.source, this.backupDirectory);

  void createBackup(String filename) {
    throw UnimplementedError;
  }

  void restoreBackup(String filename) {
    throw UnimplementedError;
  }
}
