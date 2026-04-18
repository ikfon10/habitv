package com.dabi.habitv.tray.subscriber;

import com.dabi.habitv.api.plugin.pub.Subscriber;
import com.dabi.habitv.core.event.RetrieveEvent;
import com.dabi.habitv.core.event.SearchCategoryEvent;
import com.dabi.habitv.core.event.SearchEvent;

public class SubscriberAdapter extends UpdateSubscriberAdapter {

    private final CoreSubscriber coreSubscriber;

    public SubscriberAdapter(final CoreSubscriber coreSubscriber) {
        super(coreSubscriber);
        this.coreSubscriber = coreSubscriber;
    }

    class SearchSubscriber implements Subscriber<SearchEvent> {

        @Override
        public void update(final SearchEvent event) {
            coreSubscriber.update(event);
        }
    }

    class RetrieveSubscriber implements Subscriber<RetrieveEvent> {

        @Override
        public void update(final RetrieveEvent event) {
            coreSubscriber.update(event);
        }
    }

    class SearchCategorySubscriber implements Subscriber<SearchCategoryEvent> {

        @Override
        public void update(final SearchCategoryEvent event) {
            coreSubscriber.update(event);
        }
    }

    public Subscriber<SearchEvent> buildSearchSubscriber() {
        return new SearchSubscriber();
    }

    public Subscriber<SearchCategoryEvent> buildSearchCategorySubscriber() {
        return new SearchCategorySubscriber();
    }

    public Subscriber<RetrieveEvent> buildRetrieveSubscriber() {
        return new RetrieveSubscriber();
    }
}
