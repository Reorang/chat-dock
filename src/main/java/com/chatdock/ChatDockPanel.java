package com.chatdock;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultCaret;
import javax.swing.text.Element;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import lombok.AllArgsConstructor;
import net.runelite.api.ChatMessageType;
import net.runelite.client.ui.FontManager;

class ChatDockPanel extends JPanel
{
	enum Category
	{
		ALL("All", Color.WHITE),
		GAME("Game", new Color(0xE0E0E0)),
		PUBLIC("Public", new Color(0x7FA9FF)),
		PRIVATE("Private", new Color(0x00FFFF)),
		CHANNEL("Channel", new Color(0xFF7F7F)),
		CLAN("Clan", new Color(0x7FFF7F)),
		TRADE("Trade", new Color(0xD27FFF));

		final String label;
		final Color color;

		Category(String label, Color color)
		{
			this.label = label;
			this.color = color;
		}

		static Category of(ChatMessageType type)
		{
			switch (type)
			{
				case PUBLICCHAT:
				case MODCHAT:
				case AUTOTYPER:
				case MODAUTOTYPER:
					return PUBLIC;
				case PRIVATECHAT:
				case MODPRIVATECHAT:
				case PRIVATECHATOUT:
					return PRIVATE;
				case FRIENDSCHAT:
					return CHANNEL;
				case CLAN_CHAT:
				case CLAN_MESSAGE:
				case CLAN_GUEST_CHAT:
				case CLAN_GUEST_MESSAGE:
					return CLAN;
				case TRADE:
				case TRADEREQ:
				case TRADE_SENT:
					return TRADE;
				default:
					return GAME;
			}
		}
	}

	@AllArgsConstructor
	static class Entry
	{
		final Category category;
		final LocalTime time;
		final String sender; // channel/clan name, may be empty
		final String name;   // player name, may be empty
		final String message;
	}

	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
	private static final Color BG = new Color(0x111111);
	private static final Color TIME_COLOR = new Color(0x808080);

	private final ChatDockConfig config;
	private final Deque<Entry> entries = new ArrayDeque<>();
	private final JTextPane text = new JTextPane();
	private final JScrollPane scroll;
	private Category filter = Category.ALL;

	ChatDockPanel(ChatDockConfig config)
	{
		this.config = config;
		setLayout(new BorderLayout());
		setBackground(BG);

		// Tab row, like the in-game chat tabs
		JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
		tabs.setBackground(BG);
		ButtonGroup group = new ButtonGroup();
		for (Category c : Category.values())
		{
			JToggleButton b = new JToggleButton(c.label, c == Category.ALL);
			b.setFocusable(false);
			b.addActionListener(e -> setFilter(c));
			group.add(b);
			tabs.add(b);
		}
		add(tabs, BorderLayout.NORTH);

		text.setEditable(false);
		text.setBackground(BG);
		text.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
		((DefaultCaret) text.getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);

		scroll = new JScrollPane(text);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getViewport().setBackground(BG);
		scroll.getVerticalScrollBar().setUnitIncrement(24);
		add(scroll, BorderLayout.CENTER);

		applyConfig();
	}

	void applyConfig()
	{
		Font font = FontManager.getRunescapeFont().deriveFont((float) config.fontSize());
		text.setFont(font);
		trim();
		rerender();
	}

	void addEntry(Entry e)
	{
		boolean atBottom = isAtBottom();
		entries.addLast(e);
		if (matches(e))
		{
			append(e);
		}
		trim();
		if (atBottom)
		{
			scrollToBottom();
		}
	}

	private void setFilter(Category c)
	{
		filter = c;
		rerender();
		scrollToBottom();
	}

	private boolean matches(Entry e)
	{
		return filter == Category.ALL || e.category == filter;
	}

	private void trim()
	{
		StyledDocument doc = text.getStyledDocument();
		while (entries.size() > config.maxMessages())
		{
			Entry old = entries.removeFirst();
			if (matches(old))
			{
				Element first = doc.getDefaultRootElement().getElement(0);
				try
				{
					doc.remove(0, Math.min(first.getEndOffset(), doc.getLength()));
				}
				catch (BadLocationException ignored)
				{
				}
			}
		}
	}

	private void rerender()
	{
		text.setText("");
		for (Entry e : entries)
		{
			if (matches(e))
			{
				append(e);
			}
		}
	}

	private void append(Entry e)
	{
		StyledDocument doc = text.getStyledDocument();
		try
		{
			if (config.timestamps())
			{
				doc.insertString(doc.getLength(), "[" + TIME.format(e.time) + "] ", style(TIME_COLOR, false));
			}
			if (!e.sender.isEmpty())
			{
				doc.insertString(doc.getLength(), "[" + e.sender + "] ", style(e.category.color, false));
			}
			if (!e.name.isEmpty())
			{
				String prefix = e.category == Category.PRIVATE ? "From/To " : "";
				doc.insertString(doc.getLength(), prefix + e.name + ": ", style(Color.WHITE, true));
			}
			doc.insertString(doc.getLength(), e.message + "\n", style(e.category.color, false));
		}
		catch (BadLocationException ignored)
		{
		}
	}

	private static SimpleAttributeSet style(Color color, boolean bold)
	{
		SimpleAttributeSet a = new SimpleAttributeSet();
		StyleConstants.setForeground(a, color);
		StyleConstants.setBold(a, bold);
		return a;
	}

	private boolean isAtBottom()
	{
		JScrollBar bar = scroll.getVerticalScrollBar();
		return bar.getValue() + bar.getVisibleAmount() >= bar.getMaximum() - 30;
	}

	private void scrollToBottom()
	{
		SwingUtilities.invokeLater(() ->
		{
			JScrollBar bar = scroll.getVerticalScrollBar();
			bar.setValue(bar.getMaximum());
		});
	}
}
