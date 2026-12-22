
/**
 * Extracts all hashtags from a social-media post.
 *
 * A hashtag begins at a '#', has a body of one or more letters/digits, and ends
 * at the first character that is not a letter or digit. The returned tags are
 * lowercased, stripped of the leading '#', and de-duplicated in first-seen
 * order. A lone '#' is ignored.
 *
 * @param post the text of the post;
 * @return the extracted tags (lowercased, without '#', de-duplicated, in
 *         first-seen order), or an empty array if the post contains no hashtags
 */

public class HashtagExtractor
{
    public static String[] extractHashtags(String post)
    {
        String[] emptyString = new String[0];
        if(post==null || post.length()==0)
        {
            return emptyString;
        }

        String[] result=new String[post.length()];
        int count=0;
        
        for(int i=0;i<post.length();i++)
        {
            if(post.charAt(i)=='#')
            {
                String word="";
                int startIndex=i+1;
                int endIndex=i+1;

                while(endIndex<post.length() && Character.isLetterOrDigit(post.charAt(endIndex)))
                {
                    endIndex++;
                }
                
                if(endIndex==startIndex)
                {
                    continue;
                }
                word=post.substring(startIndex, endIndex);
                word=word.toLowerCase();

                boolean isUnique=true;
                for(int k=0;k<count;k++)
                {
                    if(word.equals(result[k]))
                    {
                        isUnique=false;
                        break;
                    }
                }
                if(isUnique)
                {
                    result[count]=word;
                    count++;
                }
            }
        }
        if(count==0)
        {
            return emptyString;
        }

        String [] newRes=new String[count];
        for(int i=0;i<count;i++)
        {
            newRes[i]=result[i];
        }
        return newRes;
    }
}

