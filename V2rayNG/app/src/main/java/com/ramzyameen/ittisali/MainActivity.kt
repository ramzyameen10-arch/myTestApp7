package com.ramzyameen.ittisali

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private lateinit var store: ProfileStore
    private lateinit var adapter: ProfileNameAdapter
    private var isConnected = false

    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            launchVpnService()
        } else {
            updateConnectionUi(connected = false)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        store = ProfileStore(this)
        val recycler = findViewById<RecyclerView>(R.id.profilesList)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = ProfileNameAdapter(store.loadProfiles()) { profile ->
            store.setSelectedId(profile.id)
            adapter.setSelected(profile.id)
        }
        adapter.setSelected(store.getSelectedId())
        recycler.adapter = adapter

        findViewById<MaterialButton>(R.id.connectButton).setOnClickListener {
            if (isConnected) {
                stopVpnService()
            } else {
                requestAndStartVpn()
            }
        }

        findViewById<MaterialButton>(R.id.importButton).setOnClickListener {
            showImportDialog()
        }
    }

    private fun requestAndStartVpn() {
        val intent = VpnService.prepare(this)
        if (intent != null) {
            vpnPermissionLauncher.launch(intent)
        } else {
            launchVpnService()
        }
    }

    private fun launchVpnService() {
        val intent = Intent(this, IttisaliVpnService::class.java).apply {
            action = IttisaliVpnService.ACTION_START
        }
        startService(intent)
        updateConnectionUi(connected = true)
    }

    private fun stopVpnService() {
        val intent = Intent(this, IttisaliVpnService::class.java).apply {
            action = IttisaliVpnService.ACTION_STOP
        }
        startService(intent)
        updateConnectionUi(connected = false)
    }

    private fun updateConnectionUi(connected: Boolean) {
        isConnected = connected
        val statusText = findViewById<TextView>(R.id.statusText)
        val connectButton = findViewById<MaterialButton>(R.id.connectButton)
        if (connected) {
            statusText.text = getString(R.string.status_connected)
            connectButton.text = getString(R.string.action_disconnect)
        } else {
            statusText.text = getString(R.string.status_disconnected)
            connectButton.text = getString(R.string.action_connect)
        }
    }

    private fun showImportDialog() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 0)
        }
        val uriInput = EditText(this).apply {
            hint = getString(R.string.import_dialog_hint)
        }
        val nameInput = EditText(this).apply {
            hint = getString(R.string.import_name_hint)
        }
        container.addView(uriInput)
        container.addView(nameInput)

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.import_dialog_title))
            .setView(container)
            .setPositiveButton(getString(R.string.import_confirm)) { _, _ ->
                val uri = uriInput.text.toString()
                if (uri.isNotBlank()) {
                    val created = store.addProfileFromUri(uri, nameInput.text.toString())
                    adapter.updateItems(store.loadProfiles(), created.id)
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }
}

class ProfileNameAdapter(
    private var items: List<ProfileEntry>,
    private val onSelect: (ProfileEntry) -> Unit
) : RecyclerView.Adapter<ProfileNameAdapter.Holder>() {

    private var selectedId: String? = null

    fun setSelected(id: String?) {
        selectedId = id
        notifyDataSetChanged()
    }

    fun updateItems(newItems: List<ProfileEntry>, selected: String?) {
        items = newItems
        selectedId = selected
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_profile_name, parent, false)
        return Holder(view as com.google.android.material.card.MaterialCardView)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        val isSelected = item.id == selectedId
        val prefix = if (isSelected) "● " else ""
        holder.nameView.text = prefix + item.displayName
        holder.itemView.setOnClickListener { onSelect(item) }
    }

    override fun getItemCount(): Int = items.size

    class Holder(card: com.google.android.material.card.MaterialCardView) : RecyclerView.ViewHolder(card) {
        val nameView: TextView = card.findViewById(R.id.profileNameText)
    }
}
