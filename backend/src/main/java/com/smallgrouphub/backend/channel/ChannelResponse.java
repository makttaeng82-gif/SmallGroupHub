package com.smallgrouphub.backend.channel;

public record ChannelResponse(Long id, String name, String slug) {
    public static ChannelResponse from(Channel channel) {
        return new ChannelResponse(channel.getId(), channel.getName(), channel.getSlug());
    }
}
