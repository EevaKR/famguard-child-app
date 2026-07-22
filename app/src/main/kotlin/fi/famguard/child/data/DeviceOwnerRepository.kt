package fi.famguard.child.data

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import fi.famguard.child.admin.DeviceOwnerReceiver
import fi.famguard.child.domain.DeviceOwnerStatus

class DeviceOwnerRepository(context: Context) {

    private val appContext = context.applicationContext
    private val devicePolicyManager =
        appContext.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    private val adminComponent = ComponentName(appContext, DeviceOwnerReceiver::class.java)

    fun currentStatus(): DeviceOwnerStatus = DeviceOwnerStatus(
        isAdminActive = devicePolicyManager.isAdminActive(adminComponent),
        isDeviceOwner = devicePolicyManager.isDeviceOwnerApp(appContext.packageName),
    )

    fun adminComponentName(): ComponentName = adminComponent
}
