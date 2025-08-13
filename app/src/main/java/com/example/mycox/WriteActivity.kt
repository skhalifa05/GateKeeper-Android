package com.example.mycox

import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.nfc.*
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class WriteActivity : AppCompatActivity() {

    private lateinit var toggleButton: ToggleButton
    private lateinit var urlInput: EditText
    private lateinit var firstNameInput: EditText
    private lateinit var lastNameInput: EditText
    private lateinit var companyInput: EditText
    private lateinit var addressInput: EditText
    private lateinit var phoneInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var vCardFields: LinearLayout

    private var nfcAdapter: NfcAdapter? = null
    private var pendingIntent: PendingIntent? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_write)

        toggleButton = findViewById(R.id.toggle_button)
        urlInput = findViewById(R.id.edit_text)
        firstNameInput = findViewById(R.id.first_name)
        lastNameInput = findViewById(R.id.last_name)
        companyInput = findViewById(R.id.company)
        addressInput = findViewById(R.id.address)
        phoneInput = findViewById(R.id.phone)
        emailInput = findViewById(R.id.email)
        vCardFields = findViewById(R.id.vcard_fields)

        val btnBack: Button = findViewById(R.id.btn_back)
        btnBack.setOnClickListener { finish() }

        toggleButton.setOnCheckedChangeListener { _, isChecked ->
            urlInput.visibility = if (isChecked) EditText.GONE else EditText.VISIBLE
            vCardFields.visibility = if (isChecked) LinearLayout.VISIBLE else LinearLayout.GONE
        }

        nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        val intent = Intent(this, javaClass).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        pendingIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_MUTABLE)
        } else {
            PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT)
        }

        if (nfcAdapter == null) {
            Toast.makeText(this, "NFC not supported", Toast.LENGTH_SHORT).show()
        } else if (!nfcAdapter!!.isEnabled) {
            Toast.makeText(this, "Please turn on NFC", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        nfcAdapter?.enableForegroundDispatch(this, pendingIntent, null, null)
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableForegroundDispatch(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (NfcAdapter.ACTION_TAG_DISCOVERED == intent.action || NfcAdapter.ACTION_NDEF_DISCOVERED == intent.action) {
            val tag = intent.getParcelableExtra<Tag>(NfcAdapter.EXTRA_TAG)
            if (tag != null) {
                writeNfcTag(tag)
            } else {
                Toast.makeText(this, "No NFC tag detected!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun writeNfcTag(tag: Tag) {
        try {
            val ndef = Ndef.get(tag)
            val message = if (toggleButton.isChecked) createVCardMessage() else createUrlMessage()

            if (message == null) {
                Toast.makeText(this, "Fill in all fields!", Toast.LENGTH_SHORT).show()
                return
            }

            val nfcMessage = NdefMessage(arrayOf(message))

            if (ndef != null) {
                ndef.connect()
                if (!ndef.isWritable) {
                    Toast.makeText(this, "NFC tag is read-only!", Toast.LENGTH_SHORT).show()
                    return
                }
                ndef.writeNdefMessage(nfcMessage)
                ndef.close()
                Toast.makeText(this, "Successfully written to NFC tag!", Toast.LENGTH_SHORT).show()
            } else {
                val format = NdefFormatable.get(tag)
                if (format != null) {
                    format.connect()
                    format.format(nfcMessage)
                    format.close()
                    Toast.makeText(this, "Tag formatted and written successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "NDEF not supported on this tag!", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error writing NFC tag: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createUrlMessage(): NdefRecord? {
        val url = urlInput.text.toString().trim()
        return if (url.isNotEmpty()) {
            val uri = Uri.parse(url)
            NdefRecord.createUri(uri) // This ensures it opens in the default browser
        } else {
            null
        }
    }

    private fun createVCardMessage(): NdefRecord? {
        val firstName = firstNameInput.text.toString().trim()
        val lastName = lastNameInput.text.toString().trim()
        val company = companyInput.text.toString().trim()
        val address = addressInput.text.toString().trim()
        val phone = phoneInput.text.toString().trim()
        val email = emailInput.text.toString().trim()

        return if (firstName.isNotEmpty() && lastName.isNotEmpty() && phone.isNotEmpty() && email.isNotEmpty()) {
            val vCardData = """
                BEGIN:VCARD
                VERSION:3.0
                N:$lastName;$firstName
                FN:$firstName $lastName
                ORG:$company
                ADR:$address
                TEL:$phone
                EMAIL:$email
                END:VCARD
            """.trimIndent().toByteArray(Charsets.UTF_8)

            NdefRecord.createMime("text/x-vcard", vCardData) // Opens in contacts
        } else {
            null
        }
    }
}