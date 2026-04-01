from django.db import models
from django.utils.translation import gettext_lazy as _

from demo.demo import settings

# Patient的定义，省略了无关字段
class Patient(models.Model):
    user = models.OneToOneField(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        related_name='patient'
    )

    last_name = models.CharField(
        _("Last Name/Surname"),
        max_length=50,
        help_text=_("Patient's last name or family name")
    )

    first_name = models.CharField(
        _("First Name/Given Name"),
        max_length=50,
        help_text=_("Patient's given name")
    )

    middle_name = models.CharField(
        _("Middle Name"),
        max_length=50,
        blank=True,
        null=True,
        help_text=_("Optional middle name or initial")
    )

    birthdate = models.DateField(
        _("Date of Birth"),
        blank=True,
        null=True,
        help_text=_("Patient's date of birth")
    )

    created_at = models.DateTimeField(
        _("Created At"),
        auto_now_add=True
    )

    updated_at = models.DateTimeField(
        _("Updated At"),
        auto_now=True
    )
