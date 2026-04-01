# 说明
* 这是一个Django的基础项目。你只需要关注`demo/demo/api`目录下的代码即可。

# API参考
## Django 中通过 cache 使用 Redis

你可以通过 Django 的 `cache` 接口使用 Redis，实现：

  * 模块导入 
    ```python
    from django.core.cache import cache
    ```
  * 保存数据（带过期时间）
    ```python
    cache.set(key, value, timeout=60)
    ```

  * 获取数据
    * 如果key不存在或已经过期，返回None
    ```python
    value = cache.get(key)
    ```

  * 删除数据
    ```
    cache.delete(key)
    ```

  * 获取剩余 TTL
    * 返回剩余秒数（int）
    * 如果 key 不存在，或者没有设置过期时间，返回None
    ```python
    ttl = cache.ttl(key)
    ```

  * 通过add方法实现简单的分布式锁
    * 返回True: 设置成功（说明 key 原本不存在）
    * 返回False: 设置失败（说明 key 已存在）
    ```python
    cache.add(key, value, timeout)
    ```
## 异步任务
在`demo/demo/api/tasks.py`中`refresh_nh_token`是一个异步任务的例子。通过下面的方式可以启动异步任务。
```python3
from api.tasks import refresh_nh_token 
refresh_nh_token.delay()
```

# 待解决的问题
请按照顺序依次解决下面的问题。
1. 实现 `demo/demo/api/tasks.py`中的`sync_patient`函数, 可能使用到的API参考`nh_api.py`。在此阶段，先不需要考虑nh_api.py中提供的API是否需要改进。在实现过程中，可以修改原有的数据库表定义或者新增新的表。如果新增表，请参照`models.py`里的`Patient`。
2. 分析`nh_api.py`中的`get_token`方法，如果有需要改进的地方请改进。如果需要在异步任务中刷新token，可以调用`tasks.py`中的`refresh_nh_token`, 先不需要考虑完善它。
3. 如果你使用到了`tasks.py`中的`refresh_nh_token`, 考虑一下当前的实现是否有需要改进的地方。如有，请改进。
