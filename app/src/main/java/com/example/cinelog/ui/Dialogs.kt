package com.example.cinelog.ui

import android.content.Context
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.example.cinelog.R
import com.example.cinelog.data.local.Watchlist
import com.example.cinelog.databinding.DialogBrutalBinding

/** Neo-brutalist dialogs: ask for a name, confirm something, or pick which lists to save to. */
object Dialogs {

    private fun dp(context: Context, value: Int) =
        (value * context.resources.displayMetrics.density).toInt()

    private fun create(context: Context, title: String): Pair<AlertDialog, DialogBrutalBinding> {
        val b = DialogBrutalBinding.inflate(LayoutInflater.from(context))
        b.dialogTitle.text = title
        val dialog = AlertDialog.Builder(context).setView(b.root).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        return dialog to b
    }

    /** Text box dialog, used for creating and renaming lists. */
    fun askName(
        context: Context,
        title: String,
        initial: String = "",
        confirm: String = "SAVE",
        onDone: (String) -> Unit
    ) {
        val (dialog, b) = create(context, title)
        b.input.visibility = View.VISIBLE
        b.input.setText(initial)
        b.input.setSelection(b.input.text.length)
        b.btnOk.text = confirm
        b.btnCancel.setOnClickListener { dialog.dismiss() }
        b.btnOk.setOnClickListener {
            val name = b.input.text.toString().trim()
            if (name.isEmpty()) {
                b.input.error = "NAME REQUIRED"
            } else {
                dialog.dismiss()
                onDone(name)
            }
        }
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
        dialog.show()
        b.input.requestFocus()
    }

    /** Yes / cancel dialog. */
    fun confirm(
        context: Context,
        title: String,
        message: String,
        yesLabel: String = "YES",
        onYes: () -> Unit
    ) {
        val (dialog, b) = create(context, title)
        b.message.visibility = View.VISIBLE
        b.message.text = message
        b.btnOk.text = yesLabel
        b.btnCancel.setOnClickListener { dialog.dismiss() }
        b.btnOk.setOnClickListener {
            dialog.dismiss()
            onYes()
        }
        dialog.show()
    }

    /** Tick / untick the lists a movie belongs to. Changes apply immediately. */
    fun pickLists(
        context: Context,
        title: String,
        lists: List<Watchlist>,
        selected: Set<Long>,
        onToggle: (Watchlist, Boolean) -> Unit,
        onNewList: () -> Unit
    ) {
        val (dialog, b) = create(context, title)
        b.contentScroll.visibility = View.VISIBLE
        b.btnCancel.visibility = View.GONE
        b.btnOk.text = "DONE"
        b.btnOk.setOnClickListener { dialog.dismiss() }

        val chosen = selected.toMutableSet()

        lists.forEach { list ->
            val row = makeRow(context)
            styleRow(row, list, list.id in chosen)
            row.setOnClickListener {
                val nowChecked = if (chosen.remove(list.id)) {
                    false
                } else {
                    chosen.add(list.id)
                    true
                }
                styleRow(row, list, nowChecked)
                onToggle(list, nowChecked)
            }
            b.content.addView(row)
        }

        val newRow = makeRow(context)
        newRow.text = "+ NEW LIST"
        newRow.setBackgroundResource(R.drawable.bg_button_cyan)
        newRow.setOnClickListener {
            dialog.dismiss()
            onNewList()
        }
        b.content.addView(newRow)

        dialog.show()
    }

    private fun makeRow(context: Context) = TextView(context).apply {
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).also { it.bottomMargin = dp(context, 12) }
        setPadding(dp(context, 12), dp(context, 10), dp(context, 18), dp(context, 16))
        setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
        textSize = 14f
        setTextColor(ContextCompat.getColor(context, R.color.nb_ink))
        isClickable = true
        isFocusable = true
    }

    private fun styleRow(row: TextView, list: Watchlist, checked: Boolean) {
        row.text = (if (checked) "[X]  " else "[  ]  ") + list.name.uppercase()
        row.setBackgroundResource(if (checked) R.drawable.bg_button_yellow else R.drawable.bg_card)
    }
}
