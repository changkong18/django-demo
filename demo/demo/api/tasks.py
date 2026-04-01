from celery import shared_task
from api.models import Patient

# FIXME
# Celery异步任务，刷新调用NH系统API需要的token
@shared_task
def refresh_nh_token():
    from api.nh_api import nh_api
    nh_api.get_token()

# FIXME
"""
将patient信息同步到NH系统上.
由于用户可能多次修改信息, 这个task可能会被反复多次调用.
需要注意的是:
(1)patient在NH系统上可能已经存在, 也可能不存在.
(2)NH系统存在一个问题, 如果几乎同时使用完全相同的参数调用create_patient创建病人, 还是有可能创建两个连Id都一样的病人, 我们要尽量避免这种情况出现.
可能用到的API, 请参考 nh_api.py.
"""
@shared_task
def sync_patient(patient_id: str):
    from api.nh_api import nh_api
    # 在Patient表上查找patient_id对应的记录是否存在
    patient = Patient.objects.filter(id=patient_id).first()
    pass
