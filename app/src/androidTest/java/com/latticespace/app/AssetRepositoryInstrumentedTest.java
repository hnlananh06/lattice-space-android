package com.latticespace.app;

import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.IOException;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import com.latticespace.app.data.repository.MockEventRepository;
import com.latticespace.app.data.source.AssetJsonDataSource;
import com.latticespace.app.domain.model.event.EventData;

@RunWith(AndroidJUnit4.class)
public class AssetRepositoryInstrumentedTest {
    @Test public void packagedAssetsLoadOnOwnedBackgroundExecutor() throws Exception {
        AssetJsonDataSource source=new AssetJsonDataSource(InstrumentationRegistry.getInstrumentation().getTargetContext().getAssets());
        ExecutorService executor=Executors.newSingleThreadExecutor();
        try {
            Future<EventData> future=executor.submit(()->new MockEventRepository(source).load());
            EventData data=future.get(20,TimeUnit.SECONDS);
            assertEquals(226,data.getFloorPlan().getPlacesById().size());
            assertEquals(222,data.getNavigationGraph().getNodesById().size());
            assertEquals(230,data.getNavigationGraph().getAccessPointsById().size());
            assertEquals("1.0.4",data.getMetadata().getRevision());
            assertNull(data.getEvent().getBannerAssetPath());
        } finally { executor.shutdownNow(); }
    }
    @Test public void mainThreadAssetLoadIsExplicitlyRejected() {
        AtomicReference<Throwable> result=new AtomicReference<>();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{
            try {new AssetJsonDataSource(InstrumentationRegistry.getInstrumentation().getTargetContext().getAssets()).read("event.json");}
            catch(IOException error){result.set(error);}
        });
        assertTrue(result.get() instanceof IOException);
        assertTrue(result.get().getMessage().contains("background executor"));
    }
}
