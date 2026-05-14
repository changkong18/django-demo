import logging

from django.conf import settings

import requests
from requests.auth import HTTPBasicAuth

class NHApi(object):
    API_TOKEN_CACHE_KEY = 'niko_health_api_token'

    def __init__(self):
        self.api_url = settings.NIKO_HEALTH_API_URL
        self.api_key = settings.NIKO_HEALTH_API_KEY
        self.api_secret = settings.NIKO_HEALTH_API_SECRET

    # FIXME
    # 获取调用NH系统API需要的token
    # 从API提供方的文档获悉，每次获取到的token，其有效期是20分钟。
    def get_token(self):
        response = requests.post(
            self.api_url + '/api/identity/connect/token',
            data={
                'grant_type': 'client_credentials',
                'scope': 'external'
            },
            auth=HTTPBasicAuth(self.api_key, self.api_secret)
        )
        data = response.json()
        if not data.get('access_token'):
            return None
        return data

    # 在NH系统上创建一个病人
    """
    参数patient_data形如:
    {
        "Name": {
        "FirstName": "string",
        "LastName": "string",
        "MiddleName": "string"
        },
        "DateOfBirth": "2026-04-01",
    }
    其它字段可以省略.
    
    创建成功时，返回：
    { "Id": "string" }
    这里的Id是病人在NH系统上的唯一ID, 其它API涉及到patient id时, 皆来源于此。

    如果NH系统上已经存在First Name, Last Name, DateOfBirth (DOB) 完全一致的病人, 返回错误信息:
    [
        {
            "Code": "Validation",
            "Message": "Patient with the same Name and Birthday already exists",
        }
    ]
    注意: 此时, 返回的是List.
    """
    def create_patient(self, patient_data: dict):
        try:
            token = self.get_token()
            if not token:
                return None
            headers = {
                'Authorization': f"Bearer {token['access_token']}"
            }
            data = requests.post(
                self.api_url + f'/api/external/v1/patients',
                headers=headers,
                json=patient_data
            )
            return data.json()
        except Exception as e:
            logging.error(f"Create Patient error. Reason {e}")
        return None

    # 更新NH系统上已经存在的病人
    """
    参数patient_data形如:
        {
            "Name": {
            "FirstName": "string",
            "LastName": "string",
            "MiddleName": "string"
            },
            "DateOfBirth": "2026-04-01",
        }
    """
    def update_patient(self, patient_id: str, patient_data: dict) -> bool | dict | None:
        try:
            token = self.get_token()
            if not token:
                return None
            headers = {
                'Authorization': f"Bearer {token['access_token']}"
            }
            response = requests.put(
                self.api_url + f'/api/external/v1/patients/{patient_id}',
                headers=headers,
                json=patient_data
            )
            return {} if response.status_code == 200 else response.json()
        except Exception as e:
            logging.error(f"Update Patient error. Reason {e}")
            return None

    # 根据Name和DOB查询NH上的病人
    """
    查询结果为空[]，或者
    [
        {
          "Id": "string",
          "Name": {
            "FullName": "string",
            "First": "string",
            "Middle": "string",
            "Last": "string"
          },
          "DateOfBirthday": "2026-04-01",
        }
    ]
    这里的Id就是update_patient需要的patient_id参数.
    """
    def search_patient(self, first_name: str, last_name: str, dob) -> list[dict] | None:
        try:
            token = self.get_token()
            if not token:
                return None
            headers = {
                'Authorization': f"Bearer {token['access_token']}"
            }
            response = requests.get(
                f'{self.api_url}/api/external/v1/patients',
                headers=headers,
                params={
                    'fullName': f'{first_name} {last_name}',
                    'dateOfBirth.from': dob,
                    'dateOfBirth.to': dob,
                },
            )
            if response.status_code != 200:
                return []
            data = response.json() or {}
            return data.get('Items', [])
        except Exception as e:
            logging.error(f"Search Patient error. Reason {e}")
            return []

nh_api = NHApi()
