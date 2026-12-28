package at.echo.player;
import android.content.Context;
import android.view.SurfaceView;
import android.os.Handler;
import androidx.media3.common.*;
import androidx.media3.datasource.*;
import androidx.media3.exoplayer.*;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector;

public final class Playback {
 private final ExoPlayer player;
 public Playback(Context context,SurfaceView view,Handler events){
    DefaultHttpDataSource.Factory http=new DefaultHttpDataSource.Factory()
        .setUserAgent("ECHO PLAYER/2.7").setConnectTimeoutMs(8000).setReadTimeoutMs(15000);
    DefaultRenderersFactory renderers=new DefaultRenderersFactory(context).setEnableDecoderFallback(true);
    player=new ExoPlayer.Builder(context,renderers)
        .setMediaSourceFactory(new DefaultMediaSourceFactory(http))
        .build();
    player.setVideoSurfaceView(view);
    player.addListener(new androidx.media3.common.Player.Listener(){
        @Override public void onRenderedFirstFrame(){events.sendEmptyMessage(1);}
        @Override public void onPlaybackStateChanged(int state){if(state==androidx.media3.common.Player.STATE_ENDED)events.sendEmptyMessage(2);}
        @Override public void onVideoSizeChanged(VideoSize size){
            if(size.height>0)events.obtainMessage(4,(int)(size.width*size.pixelWidthHeightRatio),size.height).sendToTarget();
        }
        @Override public void onPlayerError(PlaybackException error){
            String reason=error.getErrorCodeName();
            for(Throwable t=error;t!=null;t=t.getCause()){
                if(t instanceof HttpDataSource.InvalidResponseCodeException){
                    reason="HTTP "+((HttpDataSource.InvalidResponseCodeException)t).responseCode;break;
                }
            }
            events.obtainMessage(3,reason).sendToTarget();
        }
    });
 }
 public void open(String url,String format){
    MediaItem.Builder item=new MediaItem.Builder().setUri(url);
    if("m3u8".equals(format))item.setMimeType(MimeTypes.APPLICATION_M3U8);
    if("ts".equals(format))item.setMimeType(MimeTypes.VIDEO_MP2T);
    player.setMediaItem(item.build());player.prepare();player.play();
 }
 public boolean isPlaying(){return player.getPlayWhenReady();}
 public void pause(){player.pause();}
 public void play(){player.play();}
 public void seek(long delta){if(player.isCurrentMediaItemSeekable())player.seekTo(Math.max(0,player.getCurrentPosition()+delta));}
 public void release(){player.release();}
}
