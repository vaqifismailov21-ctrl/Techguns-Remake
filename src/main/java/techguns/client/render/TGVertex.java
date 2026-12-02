package techguns.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix3f;
import org.joml.Vector3f;

/** Normal given in model space, turned by the pose's normal matrix. */
public final class TGVertex {
    private TGVertex(){}
    public static VertexConsumer normal(VertexConsumer vc,Matrix3f n,float x,float y,float z){
        var v=n.transform(new Vector3f(x,y,z));if(v.lengthSquared()>0)v.normalize();return vc.setNormal(v.x,v.y,v.z);
    }
}
