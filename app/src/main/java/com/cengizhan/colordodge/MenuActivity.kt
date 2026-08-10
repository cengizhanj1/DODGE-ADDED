package com.cengizhan.colordodge

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability

class MenuActivity : AppCompatActivity() {

    private lateinit var appUpdateManager: AppUpdateManager
    private val UPDATE_REQUEST_CODE = 123

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        val prefs = getSharedPreferences("colordodge_prefs", MODE_PRIVATE)

        val storedVersion = prefs.getInt("last_version_code", 0)
        val currentVersion = getCurrentVersionCode()
        var hasEverUpdated = prefs.getBoolean("has_ever_updated", false)

        // 1) Uygulama ilk kez açılıyorsa (daha önce hiç kayıt yok)
        if (storedVersion == 0) {
            prefs.edit()
                .putInt("last_version_code", currentVersion)
                .apply()
        }
        // 2) Kullanıcı bu açılışta yeni bir sürüme geçmişse
        else if (currentVersion > storedVersion) {
            hasEverUpdated = true
            prefs.edit()
                .putBoolean("has_ever_updated", true)
                .putInt("last_version_code", currentVersion)
                .apply()
        }

        // 3) Daha önce en az 1 kere güncellediyse → zorunlu update kontrolü
        if (hasEverUpdated) {
            checkForMandatoryUpdate()
        } else {
            startGameNormally()
        }
    }

    /**
     * Mevcut versionCode'u BuildConfig kullanmadan alıyoruz
     */
    private fun getCurrentVersionCode(): Int {
        val pm = packageManager
        val pInfo = pm.getPackageInfo(packageName, 0)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pInfo.longVersionCode.toInt()
        } else {
            @Suppress("DEPRECATION")
            pInfo.versionCode
        }
    }

    /**
     * Mod Seçim ekranına geçiş
     */
    private fun startGameNormally() {
        val intent = Intent(this, ModeSelectActivity::class.java)
        startActivity(intent)
        finish()
    }

    /**
     * Zorunlu güncelleme (IMMEDIATE) kontrolü
     */
    private fun checkForMandatoryUpdate() {
        appUpdateManager = AppUpdateManagerFactory.create(this)
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {
                // Güncelleme VAR → kullanıcıyı güncelleme ekranına zorla
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    AppUpdateType.IMMEDIATE,
                    this,
                    UPDATE_REQUEST_CODE
                )
            } else {
                // Güncelleme yoksa → oyuna girsin
                startGameNormally()
            }
        }.addOnFailureListener {
            // Kontrol hatalıysa da oyuna girsin
            startGameNormally()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == UPDATE_REQUEST_CODE) {
            if (resultCode != Activity.RESULT_OK) {
                // Kullanıcı güncellemeyi reddederse uygulamayı kapat
                finish()
            }
        }
    }
}
