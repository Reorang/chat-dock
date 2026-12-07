package com.chatdock;

import com.google.inject.Provides;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.time.LocalTime;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.events.ChatMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(
	name = "Chat Dock",
	description = "Shows the chat in a panel docked below the game, filling the black area",
	tags = {"chat", "dock", "stretched", "fixed"}
)
public class ChatDockPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ChatDockConfig config;

	private ChatDockPanel panel;
	private Container host;

	@Provides
	ChatDockConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ChatDockConfig.class);
	}

	@Override
	protected void startUp()
	{
		panel = new ChatDockPanel(config);
		SwingUtilities.invokeLater(this::attach);
	}

	@Override
	protected void shutDown()
	{
		final ChatDockPanel p = panel;
		final Container h = host;
		panel = null;
		host = null;
		SwingUtilities.invokeLater(() ->
		{
			if (h != null && p != null)
			{
				h.remove(p);
				h.revalidate();
				h.repaint();
			}
		});
	}

	/**
	 * The game applet sits in BorderLayout.CENTER of RuneLite's client panel.
	 * We put our chat panel in BorderLayout.SOUTH of that same panel, so it
	 * takes the space below the game (the black area in stretched/fixed mode).
	 */
	private void attach()
	{
		if (panel == null)
		{
			return;
		}

		Component game = client instanceof Component
			? (Component) client
			: client.getCanvas().getParent();
		Container parent = game == null ? null : game.getParent();

		if (parent == null || !(parent.getLayout() instanceof BorderLayout))
		{
			log.warn("Chat Dock: could not find the client panel to dock into");
			return;
		}

		host = parent;
		panel.setPreferredSize(new Dimension(0, config.height()));
		host.add(panel, BorderLayout.SOUTH);
		host.revalidate();
		host.repaint();
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (panel == null)
		{
			return;
		}

		ChatMessageType type = event.getType();
		String name = clean(event.getName());
		String sender = clean(event.getSender());
		String message = clean(event.getMessage());

		ChatDockPanel.Entry entry = new ChatDockPanel.Entry(
			ChatDockPanel.Category.of(type), LocalTime.now(), sender, name, message);

		final ChatDockPanel p = panel;
		SwingUtilities.invokeLater(() -> p.addEntry(entry));
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!ChatDockConfig.GROUP.equals(event.getGroup()) || panel == null)
		{
			return;
		}

		final ChatDockPanel p = panel;
		SwingUtilities.invokeLater(() ->
		{
			p.setPreferredSize(new Dimension(0, config.height()));
			p.applyConfig();
			if (host != null)
			{
				host.revalidate();
				host.repaint();
			}
		});
	}

	private static String clean(String s)
	{
		if (s == null)
		{
			return "";
		}
		return Text.removeTags(s.replace("<br>", " ")).replace(' ', ' ').trim();
	}
}
