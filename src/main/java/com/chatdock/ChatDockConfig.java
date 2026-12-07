package com.chatdock;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup(ChatDockConfig.GROUP)
public interface ChatDockConfig extends Config
{
	String GROUP = "chatdock";

	@Range(min = 100, max = 2000)
	@ConfigItem(
		keyName = "height",
		name = "Panel height",
		description = "Height in pixels of the chat panel docked below the game",
		position = 0
	)
	default int height()
	{
		return 550;
	}

	@Range(min = 10, max = 48)
	@ConfigItem(
		keyName = "fontSize",
		name = "Font size",
		description = "Font size of the chat text",
		position = 1
	)
	default int fontSize()
	{
		return 20;
	}

	@ConfigItem(
		keyName = "timestamps",
		name = "Show timestamps",
		description = "Prefix each message with the time it arrived",
		position = 2
	)
	default boolean timestamps()
	{
		return true;
	}

	@Range(min = 50, max = 5000)
	@ConfigItem(
		keyName = "maxMessages",
		name = "Max messages",
		description = "How many messages to keep in the panel",
		position = 3
	)
	default int maxMessages()
	{
		return 500;
	}
}
