package com.example.cinelog.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.example.cinelog.data.local.Watchlist
import com.example.cinelog.databinding.FragmentWatchlistHostBinding

/** The WATCHLIST tab: swipe left/right between lists, create / rename / delete them. */
class WatchlistHostFragment : Fragment() {

    private var _binding: FragmentWatchlistHostBinding? = null
    private val binding get() = _binding!!

    private lateinit var vm: WatchlistViewModel
    private lateinit var pagerAdapter: ListsPagerAdapter
    private var lists: List<Watchlist> = emptyList()
    private var jumpToNewest = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWatchlistHostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        vm = ViewModelProvider(requireActivity())[WatchlistViewModel::class.java]

        pagerAdapter = ListsPagerAdapter(childFragmentManager, viewLifecycleOwner.lifecycle)
        binding.pager.adapter = pagerAdapter
        binding.pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateHeader(position)
            }
        })

        vm.watchlists.observe(viewLifecycleOwner) { newLists ->
            val grew = newLists.size > lists.size
            lists = newLists
            pagerAdapter.submit(newLists)

            if (jumpToNewest && grew) {
                jumpToNewest = false
                binding.pager.post { _binding?.pager?.setCurrentItem(newLists.lastIndex, true) }
            }
            updateHeader(binding.pager.currentItem)
            // the pager may settle on a different page after a delete, so refresh once more
            binding.pager.post { _binding?.let { updateHeader(it.pager.currentItem) } }
        }

        binding.btnNew.setOnClickListener {
            Dialogs.askName(requireContext(), "NEW WATCHLIST", confirm = "CREATE") { name ->
                jumpToNewest = true
                vm.createList(name)
            }
        }

        binding.btnRename.setOnClickListener {
            val list = currentList() ?: return@setOnClickListener
            Dialogs.askName(requireContext(), "RENAME LIST", list.name, "SAVE") { name ->
                vm.renameList(list.id, name)
            }
        }

        binding.btnDelete.setOnClickListener {
            val list = currentList() ?: return@setOnClickListener
            if (lists.size <= 1) {
                Toast.makeText(requireContext(), "YOU NEED AT LEAST ONE LIST", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Dialogs.confirm(
                requireContext(),
                "DELETE LIST?",
                "\"${list.name}\" and everything saved in it will be removed.",
                "DELETE"
            ) { vm.deleteList(list.id) }
        }
    }

    private fun currentList(): Watchlist? = lists.getOrNull(binding.pager.currentItem)

    private fun updateHeader(position: Int) {
        val b = _binding ?: return
        if (lists.isEmpty()) {
            b.listName.text = "..."
            b.listCounter.text = ""
            return
        }
        val pos = position.coerceIn(0, lists.lastIndex)
        b.listName.text = lists[pos].name.uppercase()
        b.listCounter.text =
            if (lists.size > 1) "LIST ${pos + 1}/${lists.size}  ←  SWIPE  →" else "LIST 1/1"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

/** One page per watchlist. Stable ids keep pages correct when lists are added or deleted. */
class ListsPagerAdapter(
    fm: FragmentManager,
    lifecycle: Lifecycle
) : FragmentStateAdapter(fm, lifecycle) {

    private var lists: List<Watchlist> = emptyList()

    fun submit(newLists: List<Watchlist>) {
        lists = newLists
        notifyDataSetChanged()
    }

    override fun getItemCount() = lists.size
    override fun createFragment(position: Int) = WatchlistPageFragment.newInstance(lists[position].id)
    override fun getItemId(position: Int) = lists[position].id
    override fun containsItem(itemId: Long) = lists.any { it.id == itemId }
}
