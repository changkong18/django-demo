package com.example.djangodemojava.service;

import com.example.djangodemojava.client.NhApiClient;
import com.example.djangodemojava.domain.Patient;
import com.example.djangodemojava.repository.PatientRepository;
import org.springframework.stereotype.Service;

@Service
public class NhTasks {

    private final NhApiClient nhApiClient;
    private final PatientRepository patientRepository;

    public NhTasks(NhApiClient nhApiClient, PatientRepository patientRepository) {
        this.nhApiClient = nhApiClient;
        this.patientRepository = patientRepository;
    }

    // FIXME
    // Celery异步任务，刷新调用NH系统API需要的token
    public void refreshNhToken() {
        nhApiClient.getToken();
    }

    // FIXME
    /*
    将patient信息同步到NH系统上.
    由于用户可能多次修改信息, 这个task可能会被反复多次调用.
    需要注意的是:
    (1)patient在NH系统上可能已经存在, 也可能不存在.
    (2)NH系统存在一个问题, 如果几乎同时使用完全相同的参数调用createPatient创建病人, 还是有可能创建两个连Id都一样的病人, 我们要尽量避免这种情况出现.
    可能用到的API, 请参考 client/NhApiClient.java.
    */
    public void syncPatient(String patientId) {
        // 在Patient表上查找patient_id对应的记录是否存在
        Patient patient = patientRepository.findById(Long.valueOf(patientId)).orElse(null);
    }
}
