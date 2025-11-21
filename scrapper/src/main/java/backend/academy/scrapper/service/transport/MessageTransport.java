package backend.academy.scrapper.service.transport;

import backend.academy.common.model.LinkUpdate;

public interface MessageTransport {
    void sendLinkUpdate(LinkUpdate update);
}
