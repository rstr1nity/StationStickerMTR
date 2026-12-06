package com.tr1nity.stationsticker.client;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Vector3f;
import com.tr1nity.stationsticker.block.VerticalLineBlock;
import com.tr1nity.stationsticker.block.entity.VerticalLineBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import com.mojang.math.Matrix4f;
import java.util.*;

public final class VerticalLineRenderer implements BlockEntityRenderer<VerticalLineBlockEntity> {
    private static final ResourceLocation WHITE=new ResourceLocation("minecraft","textures/misc/white.png");
    public VerticalLineRenderer(BlockEntityRendererProvider.Context context) {}
    public static void reset(){VerticalLineTextures.reset();}
    public static void tick(){VerticalLineTextures.tick();}
    @Override public void render(VerticalLineBlockEntity e,float tick,PoseStack poses,MultiBufferSource buffers,int light,int overlay){
        poses.pushPose();poses.translate(.5,0,.5);poses.mulPose(Vector3f.YP.rotationDegrees(-e.getBlockState().getValue(VerticalLineBlock.FACING).toYRot()));
        boolean wall=e.getBlockState().getValue(VerticalLineBlock.WALL);
        if(wall)poses.translate(0,0,-.41);
        if(!wall)panel(poses,buffers,WHITE,-.46f,0,.46f,.55f,.22f,0xFF202124,light);
        panel(poses,buffers,WHITE,-.46f,wall?.05f:.5f,.46f,2.95f,.08f,0xFF303237,light);
        ResourceLocation texture=VerticalLineTextures.get(e);
        for(int side=0;side<(wall?1:2);side++){
            poses.pushPose();if(side==1)poses.mulPose(Vector3f.YP.rotationDegrees(180));
            surface(buffers.getBuffer(RenderType.text(texture)),poses.last().pose(),-.425f,wall?.09f:.59f,.425f,2.91f,.081f,0xFFFFFFFF,LightTexture.FULL_BRIGHT,.11f);
            poses.popPose();
        }
        poses.popPose();
    }
    private static void panel(PoseStack poses,MultiBufferSource buffers,ResourceLocation texture,float x0,float y0,float x1,float y1,float depth,int color,int light){
        var out=buffers.getBuffer(RenderType.text(texture)); var p=poses.last().pose();
        surface(out,p,x0,y0,x1,y1,depth,color,light,.12f);surface(out,p,x0,y0,x1,y1,-depth,color,light,.12f);
        var outline=WideDisplayRenderer.roundedOutline(x0,y0,x1,y1,.12f);
        for(int i=0;i<outline.length;i++){var a=outline[i];var b=outline[(i+1)%outline.length];vertex(out,p,a[0],a[1],-depth,0,0,color,light);vertex(out,p,b[0],b[1],-depth,1,0,color,light);vertex(out,p,b[0],b[1],depth,1,1,color,light);vertex(out,p,a[0],a[1],depth,0,1,color,light);}
    }
    private static void surface(VertexConsumer out,Matrix4f p,float x0,float y0,float x1,float y1,float z,int color,int light,float radius){
        var outline=WideDisplayRenderer.roundedOutline(x0,y0,x1,y1,radius);float cx=(x0+x1)/2,cy=(y0+y1)/2;
        for(int i=0;i<outline.length;i++)for(int reverse=0;reverse<2;reverse++){
            var a=outline[reverse==0?i:(i+1)%outline.length];var b=outline[reverse==0?(i+1)%outline.length:i];
            vertex(out,p,cx,cy,z,.5f,.5f,color,light);vertex(out,p,a[0],a[1],z,(a[0]-x0)/(x1-x0),1-(a[1]-y0)/(y1-y0),color,light);
            vertex(out,p,b[0],b[1],z,(b[0]-x0)/(x1-x0),1-(b[1]-y0)/(y1-y0),color,light);vertex(out,p,b[0],b[1],z,(b[0]-x0)/(x1-x0),1-(b[1]-y0)/(y1-y0),color,light);
        }
    }
    private static void vertex(VertexConsumer out,Matrix4f p,float x,float y,float z,float u,float v,int c,int light){out.vertex(p,x,y,z).color((c>>>16)&255,(c>>>8)&255,c&255,(c>>>24)&255).uv(u,v).uv2(light).endVertex();}
    @Override public boolean shouldRenderOffScreen(VerticalLineBlockEntity e){return true;}
}
