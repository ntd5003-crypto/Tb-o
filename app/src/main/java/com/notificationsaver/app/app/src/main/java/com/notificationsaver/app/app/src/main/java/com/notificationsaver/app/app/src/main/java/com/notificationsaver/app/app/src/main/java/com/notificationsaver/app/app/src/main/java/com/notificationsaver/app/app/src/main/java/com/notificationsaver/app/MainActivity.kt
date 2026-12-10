package com.notificationsaver.app

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.notificationsaver.app.databinding.ActivityMainBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var adapter: AppGroupAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = AppGroupAdapter {
            Toast.makeText(this, "App: $it", Toast.LENGTH_SHORT).show()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.btnEnable.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        binding.btnClearAll.setOnClickListener {
            viewModel.clearAll()
            Toast.makeText(this, "Đã xóa tất cả", Toast.LENGTH_SHORT).show()
        }

        lifecycleScope.launch {
            viewModel.apps.collectLatest { list ->
                adapter.submitList(list)
            }
        }

        checkPermission()
    }

    private fun checkPermission() {
        if (!isNotificationServiceEnabled()) {
            binding.btnEnable.visibility = android.view.View.VISIBLE
            binding.statusText.text = "Chưa bật quyền đọc thông báo"
        } else {
            binding.btnEnable.visibility = android.view.View.GONE
            binding.statusText.text = "Đang lắng nghe thông báo..."
        }
    }

    private fun isNotificationServiceEnabled(): Boolean {
        val pkgName = packageName
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        if (!TextUtils.isEmpty(flat)) {
            val names = flat.split(":")
            for (name in names) {
                val componentName = ComponentName.unflattenFromString(name)
                if (componentName != null && TextUtils.equals(pkgName, componentName.packageName)) {
                    return true
                }
            }
        }
        return false
    }

    override fun onResume() {
        super.onResume()
        checkPermission()
    }
}
