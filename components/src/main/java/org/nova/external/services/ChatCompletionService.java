package org.nova.external.services;

import org.nova.tracing.Trace;

public abstract class ChatCompletionService
{
    abstract public String complete(Trace parent,String systemMessage,String input);
}
