# Java 版本说明

改java分支从main分支的python实现迁移而来。

请按照顺序依次解决下面的问题。
1. 实现 `src/main/java/com/example/djangodemojava/service/NhTasks.java`中的`syncPatient`方法, 可能使用到的API参考`src/main/java/com/example/djangodemojava/client/NhApiClient.java`。在此阶段，先不需要考虑NhApiClient.java中提供的API是否需要改进。在实现过程中，可以修改原有的数据库表定义或者新增新的表。如果新增表，请参照`src/main/java/com/example/djangodemojava/domain/Patient.java`。
2. 分析`NhApiClient.java`中的`getToken`方法，如果有需要改进的地方请改进。如果需要在异步任务中刷新token，可以调用`refreshNhToken`, 先不需要考虑完善它。
3. 如果你使用到了`refreshNhToken`, 考虑一下当前的实现是否有需要改进的地方。如有，请改进。