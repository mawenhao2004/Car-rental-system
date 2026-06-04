# legacy 目录说明

原 `db/legacy/*.sql` 增量脚本已全部合并至 **`../51a_01.sql`** 并删除。

新环境或全量重建请只执行：

```powershell
.\tools\init-database.ps1
```

或直接导入 `db/51a_01.sql`。
